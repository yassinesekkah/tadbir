package com.procureflow.backend;

import com.procureflow.backend.infrastructure.adapter.in.cli.BootstrapAdminCommand;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BackendApplication {

    public static void main(String[] args) {
        if (BootstrapAdminCommand.isRequested(args)) {
            System.exit(BootstrapAdminCommand.run(BackendApplication.class, args));
            return;
        }
        SpringApplication.run(BackendApplication.class, args);
    }

}
