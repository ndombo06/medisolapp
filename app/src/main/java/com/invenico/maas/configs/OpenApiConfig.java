
package com.invenico.maas.configs;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    @Profile({"prod", "live"})
    public OpenAPI createLiveServer() {
        final List<Server> serverList = new ArrayList<>();

        //Dev
        Server server = new Server();
        server.setUrl("https://my.jugaad.co.zw/api");
        server.setDescription("When deployed to live server");
        serverList.add(server);

        return new OpenAPI()
                .servers(serverList)
                .info(new Info()
                        .title("Donation API")
                        .version("Version 2023.1")
                        .description("Jugaad Core Services API . \uD83D\uDE0E")
                        .termsOfService("https://jugaad.co.zw/terms/"));
    }

    @Bean
    @Profile({"local", "test"})
    public OpenAPI createLocalServer() {
        final List<Server> serverList = new ArrayList<>();

        //Localhost
        final Server server2 = new Server();
        server2.setUrl("http://localhost:8405/api");
        server2.setDescription("When run from local machine");
        serverList.add(server2);

        return new OpenAPI()
                .servers(serverList)
                .info(new Info()
                        .title("Bill API")
                        .version("Version 2022.1")
                        .description("Jugaad Core Integration API . \uD83D\uDE0E")
                        .termsOfService("https://jugaad.co.zw/terms/"));
    }

    @Bean
    @Profile({"dev"})
    public OpenAPI createDevServer() {
        final List<Server> serverList = new ArrayList<>();

        //89.117.59.31
        final Server server2 = new Server();
        server2.setUrl("https://api.maas.jugaad.co.zw/api");
        server2.setDescription("When run from dev server");
        serverList.add(server2);

        return new OpenAPI()
                .servers(serverList)
                .info(new Info()
                        .title("Bill API")
                        .version("Version 2022.1")
                        .description("Jugaad Core Integration API . \uD83D\uDE0E")
                        .termsOfService("https://jugaad.co.zw/terms/"));
    }
}
