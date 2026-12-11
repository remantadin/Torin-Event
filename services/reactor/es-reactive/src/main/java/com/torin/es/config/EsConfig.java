package com.torin.es.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.InputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.util.Collection;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.data.elasticsearch.client.elc.ReactiveElasticsearchConfiguration;
import org.springframework.data.elasticsearch.repository.config.EnableReactiveElasticsearchRepositories;

import co.elastic.clients.json.JsonpMapper;
import co.elastic.clients.json.jackson.Jackson3JsonpMapper;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.cfg.DateTimeFeature;
import tools.jackson.databind.cfg.JsonNodeFeature;
import tools.jackson.databind.json.JsonMapper;

import org.springframework.data.elasticsearch.client.ClientConfiguration;
import org.springframework.data.elasticsearch.client.ClientConfiguration.MaybeSecureClientConfigurationBuilder;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(EsProperties.class)
@EnableReactiveElasticsearchRepositories
public class EsConfig extends ReactiveElasticsearchConfiguration {
	private final EsProperties properties;

	public EsConfig(EsProperties properties) {
		this.properties = properties;
	}

	@Bean
	@Override
	public ClientConfiguration clientConfiguration() {
		String[] addresses = properties.getUris().stream()
				.map(uri -> URI.create(uri).getAuthority())
				.toArray(String[]::new);
		
		MaybeSecureClientConfigurationBuilder builder = ClientConfiguration.builder()
				.connectedTo(addresses);
		if (properties.isHttps()) {
			builder.usingSsl(createSslContext());
		}
		if (properties.getUsername() != null && !properties.getUsername().isEmpty()
				&& properties.getPassword() != null) {
			builder.withBasicAuth(properties.getUsername(), properties.getPassword());
		}
		return builder.build();
	}

	@Bean
	@Override
	public JsonpMapper jsonpMapper() {
		JsonMapper jsonMapper = JsonMapper.builder()
				.enable(JsonNodeFeature.WRITE_NULL_PROPERTIES)
				.enable(JsonNodeFeature.READ_NULL_PROPERTIES)
				.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
				.configure(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS, false)
				.build();
		return new Jackson3JsonpMapper(jsonMapper);
	}

	private SSLContext createSslContext() {
		try {
			CertificateFactory factory = CertificateFactory.getInstance("X.509");

			KeyStore trustStore = KeyStore.getInstance(KeyStore.getDefaultType());

			trustStore.load(null, null);

			try (InputStream input = Files.newInputStream(
					Path.of(properties.getCertificatePath()))) {

				Collection<? extends Certificate> certificates = factory.generateCertificates(input);

				int i = 0;
				for (Certificate certificate : certificates) {
					trustStore.setCertificateEntry(
							"es-ca-" + i++,
							certificate);
				}

				if (i == 0) {
					throw new IllegalStateException(
							"No certificates found in PEM file");
				}
			}

			TrustManagerFactory trustManagerFactory = TrustManagerFactory.getInstance(
					TrustManagerFactory.getDefaultAlgorithm());

			trustManagerFactory.init(trustStore);

			SSLContext sslContext = SSLContext.getInstance("TLS");

			sslContext.init(
					null,
					trustManagerFactory.getTrustManagers(),
					null);

			return sslContext;

		} catch (Exception e) {
			throw new IllegalStateException(
					"Failed to configure Elasticsearch SSL",
					e);
		}
	}
}
