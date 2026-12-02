package com.hashimoto1a.loja_api;

import org.springframework.boot.SpringApplication;

public class TestLojaApiApplication {

	public static void main(String[] args) {
		SpringApplication.from(LojaApiApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
