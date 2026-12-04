package com.polarbookshop.catalogservice.config;

import lombok.Getter;
import lombok.Setter;

import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "polar")
public class PolarProperties {

	/**
	 * A message to welcome users.
	 */
	private String greeting;

}
