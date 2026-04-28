package no.catenda.authz.infrastructure.persistence;

import com.zaxxer.hikari.HikariDataSource;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Logger;
import javax.sql.DataSource;
import jakarta.annotation.Nullable;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/**
 * This spring-configuration is applied by {@link PersistenceConfig} parent-configuration class.
 * Due to that it doesn't require @Configuration annotation.
 */
@Slf4j
class AutoRotatingDataSourceConfig {
  public static final int FILEWATCHER_INITIAL_DELAY_SEC = 5;
  public static final int FILEWATCHER_POLL_INTERVALS_SEC = 5;

  private final DataSourceProperties configProps;

  AutoRotatingDataSourceConfig(
      @Qualifier("spring.datasource-org.springframework.boot.jdbc.autoconfigure.DataSourceProperties")
      DataSourceProperties configProps) {
    this.configProps = configProps;
  }

  private DynamicDataSource ds;

  @Bean
  @Primary
  DataSource dataSource() throws IOException {
    this.ds = new DynamicDataSource(buildDataSource());

    if (configProps.getUsername().startsWith("file:")) {
      log.info("Config - persistence - registering auto-rotating datasource watcher for database username, watching: " + configProps.getUsername());
      startWatcher(Paths.get(configProps.getUsername().replaceFirst("^file:", "")));
    }
    if (configProps.getPassword().startsWith("file:")) {
      log.info("Config - persistence - registering auto-rotating datasource watcher for database password, watching: " + configProps.getPassword());
      startWatcher(Paths.get(configProps.getPassword().replaceFirst("^file:", "")));
    }

    return ds;
  }

  private void rotateDataSource() throws IOException {
    log.info("Config - persistence - refreshing datasource with new credentials...");
    ds.swap(buildDataSource());
    log.info("Config - persistence - refresh done.");
  }

  private DataSource buildDataSource() throws IOException {
    return configProps.initializeDataSourceBuilder()
        .username(getSecretFrom(configProps.getUsername()))
        .password(getSecretFrom(configProps.getPassword())).type(HikariDataSource.class)
        .build();
  }

  private void startWatcher(Path file) {
    final AtomicLong lastModified = new AtomicLong(file.toFile().lastModified());
    Executors.newSingleThreadScheduledExecutor().scheduleWithFixedDelay(() -> {
      try {
        long lm = Files.getLastModifiedTime(file).toMillis();
        if (lm > lastModified.get()) {
          log.info("Config - persistence - detected modification in file: " + file);
          lastModified.set(lm);

          rotateDataSource();
        }
      } catch (Exception e) {
        e.printStackTrace();
      }
    }, FILEWATCHER_INITIAL_DELAY_SEC, FILEWATCHER_POLL_INTERVALS_SEC, TimeUnit.SECONDS);
  }

  private static @Nullable String getSecretFrom(String username) throws IOException {
    if (username != null && username.startsWith("file:")) {
      String path = username.substring(5);
      username = Files.readString(Paths.get(path)).trim();
    }
    return username;
  }

  @PostConstruct
  void postConstruct() {
    log.info("Spring-Config applied: {}", this);
  }

  public static class DynamicDataSource implements DataSource {

    private final AtomicReference<DataSource> delegate = new AtomicReference<>();

    public DynamicDataSource(DataSource dataSource) {
      delegate.set(dataSource);
    }

    public void swap(DataSource ds) {
      delegate.set(ds);
    }

    @Override
    public Connection getConnection() throws SQLException {
      return delegate.get().getConnection();
    }

    @Override
    public Connection getConnection(String username, String password) throws SQLException {
      return delegate.get().getConnection(username, password);
    }

    @Override
    public PrintWriter getLogWriter() throws SQLException {
      return delegate.get().getLogWriter();
    }

    @Override
    public void setLogWriter(PrintWriter out) throws SQLException {
      delegate.get().setLogWriter(out);
    }

    @Override
    public void setLoginTimeout(int seconds) throws SQLException {
      delegate.get().setLoginTimeout(seconds);
    }

    @Override
    public int getLoginTimeout() throws SQLException {
      return delegate.get().getLoginTimeout();
    }

    @Override
    public Logger getParentLogger() throws SQLFeatureNotSupportedException {
      return delegate.get().getParentLogger();
    }

    @Override
    public <T> T unwrap(Class<T> iface) throws SQLException {
      return delegate.get().unwrap(iface);
    }

    @Override
    public boolean isWrapperFor(Class<?> iface) throws SQLException {
      return delegate.get().isWrapperFor(iface);
    }
  }
}
