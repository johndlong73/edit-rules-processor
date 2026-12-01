package com.gdit.applications.editrules;

import org.springframework.boot.SpringApplication;

public class TestEditRulesProcessorApplication {

	public static void main(String[] args) {
		SpringApplication.from(EditRulesProcessorApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
