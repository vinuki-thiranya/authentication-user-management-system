package com.AutoService.SpareParts;

import org.modelmapper.ModelMapper;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.context.annotation.Bean;


@SpringBootApplication
@ServletComponentScan
public class SparePartsApplication {

	public static void main(String[] args) {
		SpringApplication.run(SparePartsApplication.class, args);
	}
	@Bean
	public ModelMapper modelMapper() {
		return new ModelMapper();
	}
}
