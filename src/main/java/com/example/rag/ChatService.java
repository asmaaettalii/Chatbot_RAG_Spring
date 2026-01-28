package com.example.rag;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.Set;

import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY;

@Service
public class ChatService {

        private static final String SYSTEM_PROMPT = """
                        Vous êtes un expert dans divers domaines, capable de fournir des informations détaillées et précises.
                        En utilisant le contexte fourni par les conversations récentes, répondez à la nouvelle question de manière concise et informative.
                        Limitez votre réponse à un maximum de trois phrases.
                        Votre réponse doit toujours être au format texte simple.
                        """;

        private final ChatClient chatClient;
        private final ChatMemory chatMemory;

        public ChatService(ChatClient.Builder chatClientBuilder, VectorStore vectorStore) {
                this.chatMemory = new InMemoryChatMemory();

                // QuestionAnswerAdvisor nécessite SearchRequest dans la version M1
                SearchRequest searchRequest = SearchRequest.defaults();
                QuestionAnswerAdvisor questionAnswerAdvisor = new QuestionAnswerAdvisor(vectorStore, searchRequest);

                this.chatClient = chatClientBuilder
                                .defaultSystem(SYSTEM_PROMPT)
                                .defaultAdvisors(
                                                new MessageChatMemoryAdvisor(chatMemory),
                                                questionAnswerAdvisor)
                                .build();
        }

        public ChatResponse ask(String question, String conversationId, Set<String> sourceFiles) {
                // Remarque : Spring AI M1 ne prend pas encore en charge le filtrage par fichier
                // via FILTER_EXPRESSION.
                // Par conséquent, tous les documents indexés seront utilisés comme contexte.
                return chatClient.prompt()
                                .user(question)
                                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, conversationId))
                                .call()
                                .chatResponse();
        }
}
