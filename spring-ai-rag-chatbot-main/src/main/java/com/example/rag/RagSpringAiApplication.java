package com.example.rag;

import com.vaadin.flow.component.page.AppShellConfigurator;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Application principale pour le Chatbot RAG avec Spring AI.
 */
@SpringBootApplication
public class RagSpringAiApplication implements AppShellConfigurator {

	public static void main(String[] args) {
		SpringApplication.run(RagSpringAiApplication.class, args);
	}

}
