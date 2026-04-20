package no.catenda.authz.e2e.persistence;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.sqlobject.SqlObjectPlugin;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class JdbiConnection {

  @Getter
  private final Jdbi jdbi;

  public static JdbiConnection connect(String databaseUrl){
    Jdbi jdbi = Jdbi.create(databaseUrl);
    //support interfaces (ex. MainEntityE2ERepository) with annotations for sql queries
    jdbi.installPlugin(new SqlObjectPlugin());
    //register custom mapper for an entity
    jdbi.registerRowMapper(new MainEntityE2ERepository.MainEntityJdbiMapper());
    return new JdbiConnection(jdbi);
  }


//
//  public static void main(String[] args) {
//
//
//    List<User> users = jdbi.withHandle(handle -> {// Easy mapping to any type
//      return handle.createQuery("SELECT * FROM \"user\" ORDER BY \"name\"")
//          .mapToBean(User.class)
//          .list();
//    });
//
//    assertThat(users).containsExactly(
//        new User(0, "Alice"),
//        new User(1, "Bob"),
//        new User(2, "Clarice"),
//        new User(3, "David"));
//
//    List<String> names = jdbi.withExtension(TestRepository.class, testRepository -> {
//        testRepository.insertUser(4, "Tom");
//        testRepository.insertUser(5,  "Mike");
//        return testRepository.findNames();
//    });
//
//    assertThat(names).containsExactly(
//        "Alice",
//        "Bob",
//         "Clarice",
//         "David");
//  }

}
