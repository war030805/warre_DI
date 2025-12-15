# AutoWarred — Java Dependency Injection Framework

**Auteur:** Warre Wilms  
**Framework:** AutoWarred

## Start app
```java
@AutoWarredApplication
public class Main {
    public static void main(String[] args) {
        AutoWarredApp.run(Main.class);
    }
}
```
## Maak componenten

Er zijn 4 verschillende scopes:
1. Component: deze wordt altijd opnieuw gemaakt
2. Transient: deze wordt per request opnieuw gemaakt
3. Singleton: deze wordt maar 1 keer gemaakt en wordt in het begin van de applicatie aangemaakt
```java
@Transient
public class UserService {
    private final InMemUserRepository userRepository;

    public UserService(InMemUserRepository userRepository) {
        this.userRepository = userRepository;
    }
}

@Singleton
public class InMemUserRepository {
}
```

## Maak een Http controller
```java
@RestController
@RequestMapping(path = "/api/user")
public class UserController {
    
    private final UserService userService;
    
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @RequestMapping(method = RequestMethod.POST)
    public UserDto makeUser(
            @RequestBody CreateUserDto createUser

    ) {
        User user=userService.createUser(createUser.username(), createUser.email());

        return UserDto.fromDomain(user);
    }
    
    @RequestMapping(path = "/{userId}/game/{gameId}", method = RequestMethod.PUT)
    public UserWithGamesDto addGameToUser(
            @PathVariable("userId") int userId,
            @PathVariable("gameId") int gameId
    ) {
        return userService.addGameToUser(new UserId(userId), new GameId(gameId));
    }
}
```


## Injecteren via een interface
Je kan ook injecteren via een interface zolang er 1 klasse is die die implementeert kan je die klasse implementeren
```java
@Transient
public class GameService {
    private final GameRepository gameRepository;

    public GameService(GameRepository gameRepository) {
        this.gameRepository = gameRepository;
    }
}

public interface GameRepository {
}

@Singleton
public class InMemGameRepository implements GameRepository {
}
```
## Een lion maken
Een lion is een component dat je aanmaakt via een functie in een Configuration klasse op deze manier kan je meer controleren over het injecteren
```java
@Configuration
public class AppConfig {

    @Lion
    public StartGameData getStartGameData(InMemGameRepository inMemGameRepository) {
        return new StartGameData(inMemGameRepository);
    }
    
}
```

## Meerdere componenten injecteren via een list
Je kan meerdere componenten injecteren via een list zolang ze dezelfde klasse zijn. Dit kan via een interface die meerdere en/of meerdere lions die dezelfde klasse terug geven

### interface
```java
@Component
public class TestListInterface {
    public TestListInterface(List<ListInterface> list) {

    }
}

public interface ListInterface {
}

@Component
public class ImplementingDep2 implements ListInterface {
}

@Component
public class ImplementingDep1 implements ListInterface{
}
```

### Lion
```java
@Configuration
public class AppConfig {

    @Lion
    public ListForClass makeListForClass1() {
        return new ListForClass(1);
    }

    @Lion
    public ListForClass makeListForClass2() {
        return new ListForClass(2);
    }
}

public class ListForClass {
    public final int i;

    public ListForClass(int i) {
        this.i = i;
    }
}

@Component
public class TestList {
    public TestList(List<ListForClass> list) {

    }
}
```

## Console controller
Dit is een controller dat je kan besturen via de console je kan met deze functies ook injecteren zoals een component. Je typt in de console de naam dat je aan de mapping hebt gegeven.

```java
@ConsoleController
public class ConsoleUserGameController {
    private final UserService userService;

    public ConsoleUserGameController(UserService userService) {
        this.userService = userService;
    }

    @ConsoleInputMapping("makeUserWithAllGames")
    public void userWithAllGames(UserAllGameAdder userAllGameAdder) {
        var userId=userAllGameAdder.addUserAndGame();
        UserWithGamesDto userWithGamesDto=userService.getUserWithGames(userId);
    }
}
```

## AfterAppStartUp
Je kan deze annotatie zetten op een functie van een component. Deze functie wordt dan uitgevoerd in het na het starten van de applicatie

```java
@Component
public class AfterAppStartUpDemo {
    private static final AutoWarredLogger logger=AutoWarredLogger.getLogger(AfterAppStartUpDemo.class);
    
    @AfterAppStartUp
    public void addUsers() {
        logger.info("ik ben opgestart");
    }
}
```

# code compileren
```shell
./gradlew :DI:classes
```

# demo runnen
```shell
./gradlew :App:run
```

# tests runnen
```shell
./gradlew :DI:test
```
