package no.catenda.authz.e2e.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import no.catenda.authz.domain.main.MainEntity;
import org.jdbi.v3.core.mapper.RowMapper;
import org.jdbi.v3.core.statement.StatementContext;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;

public interface MainEntityE2ERepository {

  @SqlUpdate("INSERT INTO \"main_entities\" (id, \"name\", \"greeting\") VALUES (:id, :name, :greeting)")
  int insertMainEntity(@Bind("id") UUID id, @Bind("name") String name, @Bind("greeting") String greeting);

  default int insertMainEntity(MainEntity main){
    return insertMainEntity(main.getId(), main.getName(), main.getGreeting());
  }

  @SqlQuery("SELECT * FROM \"main_entities\" where name = ?")
  List<MainEntity> findByName(String name);

  class MainEntityJdbiMapper implements RowMapper<MainEntity> {
    @Override
    public MainEntity map(ResultSet rs, StatementContext ctx) throws SQLException {
      return new MainEntity(
          rs.getObject("id", UUID.class),
          rs.getString("name"),
          rs.getString("greeting")
      );
    }
  }
}
