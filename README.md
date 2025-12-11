# Running the project

`mvn spring-boot:run`

Wait for the application to start

Open http://localhost:8080/ to view the application.

Default credentials are admin@vaadin.com/admin for admin access and
barista@vaadin.com/barista for normal user access.

# Running the project as an executable jar

The project is configured to automatically make the build artifact runnable using `java -jar`.
By default you can thus also run the project by executing the war file:
```
java -jar target/###artifactId###-1.0-SNAPSHOT.war
```

If you want to produce a `jar` file instead of a `war` file, change the packaging type in `pom.xml` to `<packaging>jar</packaging>`.

You also need to configure Vaadin resources and Designer templates to be included into the jar:

```xml
<build>
 ...
    <resources>
        <resource>
            <directory>src/main/webapp</directory>
                <filtering>false</filtering>
        </resource>
        <resource>
            <directory>src/main/resources</directory>
                <filtering>false</filtering>
        </resource>
    </resources>
 ...
</build>
```

# Running integration tests

Integration tests are implemented using TestBench. The tests take tens of minutes to run and are therefore included in a separate profile. 

First ensure that the selenium docker container is running, it can be started with: 

```
docker compose up -d
```

The `AbstractIT.java` class has a hardcoded IP for the `APP_URL` this is the docker host ip which can be checked with `ip a` and looking for the `docker0` interface and it's ip, typically starting in 172 at least on linux. 

To run the tests, execute

`mvn verify -Pit`

NOTE: Running all the integration tests can take a significant time, 15 or even 20 minutes! 

To run a single test class first ensure the appliciton is runing with: 

```
mvn spring-boot:run
```

NOTE: starting the server manually is NOT needed when running all the integration tests, only when running individual testclasses or methods. 

then use: 

```
mvn verify -Pit -Dtest=UpdateOrderIT
```

and finally remember to kill the server after the tests have been run! 


For the tests to run a valid TestBench license is required to be installed.

# Running scalability tests

Scalability tests can be run as follows

1. Configure the number of concurrent users and a suitable ramp up time in the end of the `src/test/scala/*.scala` files, e.g.:
	```setUp(scn.inject( rampUsers(50) over (60 seconds)) ).protocols(httpProtocol)```

2. If you are not running on localhost, configure the baseUrl in the beginning of the `src/test/scala/*.scala` files, e.g.:

	```val baseUrl = "http://my.server.com"```

3. Make sure the server is running at the given URL. To run the local server, use
  ```mvn spring-boot:run```

4. Start a test from the command line, e.g.:
	 ```mvn -Pscalability gatling:execute -Dgatling.simulationClass=com.vaadin.starter.bakery.Barista```

5. Test results are stored into target folder, e.g.:
	```target/gatling/Barista-1487784042461/index.html```

# Developing the project

The project can be imported into the IDE of your choice as a Maven project

The views are created using Vaadin Designer. To edit the views visually,
you need to install the Vaadin Designer plug-in.

In Eclipse, open Marketplace, search for "vaadin" and install Vaadin
Designer 2.x

In IntelliJ, go to "Preferences" -> "Plugins" -> "Browse Repositories",
search for "Vaadin Designer 2" and install "Vaadin Designer"

# License
A paid Pro or Prime subscription is required for creating a new software project from this starter. After its creation, results can be used, developed and distributed freely, but licenses for the used commercial components are required during development. The starter or its parts cannot be redistributed as a code example or template.

For full terms, see LICENSE
