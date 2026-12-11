package com.torin.manager.jpa.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.torin.manager.jpa.adapter.AccessHashAdapter;
import com.torin.manager.jpa.adapter.HandlerAdapter;
import com.torin.manager.jpa.adapter.HandlerRoutingAdapter;
import com.torin.manager.jpa.adapter.NoOpAccessHashAdapter;
import com.torin.manager.jpa.adapter.NoOpHandlerAdapter;
import com.torin.manager.jpa.adapter.NoOpHandlerRoutingAdapter;
import com.torin.manager.jpa.adapter.NoOpNotificationsAdapter;
import com.torin.manager.jpa.adapter.NoOpOperationAdapter;
import com.torin.manager.jpa.adapter.NoOpOutboxAdapter;
import com.torin.manager.jpa.adapter.NoOpSessionsAdapter;
import com.torin.manager.jpa.adapter.NoOpTaskChatAdapter;
import com.torin.manager.jpa.adapter.NoOpWordGroupAllAdapter;
import com.torin.manager.jpa.adapter.NoOpWorkerAdapter;
import com.torin.manager.jpa.adapter.NoOpWriterAdapter;
import com.torin.manager.jpa.adapter.NotificationsAdapter;
import com.torin.manager.jpa.adapter.OperationAdapter;
import com.torin.manager.jpa.adapter.OutboxAdapter;
import com.torin.manager.jpa.adapter.SessionsAdapter;
import com.torin.manager.jpa.adapter.TaskChatAdapter;
import com.torin.manager.jpa.adapter.WordGroupAllAdapter;
import com.torin.manager.jpa.adapter.WorkerAdapter;
import com.torin.manager.jpa.adapter.WriterAdapter;
import com.torin.manager.jpa.port.AccessHashPort;
import com.torin.manager.jpa.port.HandlerPort;
import com.torin.manager.jpa.port.HandlerRoutingPort;
import com.torin.manager.jpa.port.NotificationsPort;
import com.torin.manager.jpa.port.OperationPort;
import com.torin.manager.jpa.port.OutboxPort;
import com.torin.manager.jpa.port.SessionsPort;
import com.torin.manager.jpa.port.TaskChatPort;
import com.torin.manager.jpa.port.WordGroupAllPort;
import com.torin.manager.jpa.port.WorkerPort;
import com.torin.manager.jpa.port.WriterPort;
import com.torin.manager.jpa.repository.AccessHashRepository;
import com.torin.manager.jpa.repository.HandlerRepository;
import com.torin.manager.jpa.repository.HandlerRoutingRepository;
import com.torin.manager.jpa.repository.NotificationsRepository;
import com.torin.manager.jpa.repository.OperationRepository;
import com.torin.manager.jpa.repository.SessionsRepository;
import com.torin.manager.jpa.repository.TaskChatRepository;
import com.torin.manager.jpa.repository.WordGroupAllRepository;
import com.torin.manager.jpa.repository.WorkerRepository;
import com.torin.manager.jpa.repository.WriterRepository;

import jakarta.persistence.EntityManager;

@Configuration
public class JPAModuleConfig {
    @Bean
    @ConditionalOnProperty(name = "postgres.enabled", havingValue = "true", matchIfMissing = true)
    HandlerPort handlerAdapter(HandlerRepository handlerRepository, EntityManager entityManager) {
        return new HandlerAdapter(handlerRepository, entityManager);
    }

    @Bean
    @ConditionalOnProperty(name = "postgres.enabled", havingValue = "false")
    HandlerPort noopHandlerAdapter() {
        return new NoOpHandlerAdapter();
    }

    @Bean
    @ConditionalOnProperty(name = "postgres.enabled", havingValue = "true", matchIfMissing = true)
    NotificationsPort notificationsAdapter(NotificationsRepository notificationsRepository, EntityManager entityManager) {
        return new NotificationsAdapter(notificationsRepository, entityManager);
    }

    @Bean
    @ConditionalOnProperty(name = "postgres.enabled", havingValue = "false")
    NotificationsPort noopNotificationsAdapter() {
        return new NoOpNotificationsAdapter();
    }

    @Bean
    @ConditionalOnProperty(name = "postgres.enabled", havingValue = "true", matchIfMissing = true)
    TaskChatPort taskChatAdapter(TaskChatRepository taskChatRepository, EntityManager entityManager) {
        return new TaskChatAdapter(taskChatRepository, entityManager);
    }

    @Bean
    @ConditionalOnProperty(name = "postgres.enabled", havingValue = "false")
    TaskChatPort noopTaskChatAdapter() {
        return new NoOpTaskChatAdapter();
    }

    @Bean
    @ConditionalOnProperty(name = "postgres.enabled", havingValue = "true", matchIfMissing = true)
    WordGroupAllPort wordGroupAllAdapter(WordGroupAllRepository wordGroupAllRepository, EntityManager entityManager) {
        return new WordGroupAllAdapter(wordGroupAllRepository, entityManager);
    }

    @Bean
    @ConditionalOnProperty(name = "postgres.enabled", havingValue = "false")
    WordGroupAllPort noopWordGroupAllAdapter() {
        return new NoOpWordGroupAllAdapter();
    }

    @Bean
    @ConditionalOnProperty(name = "postgres.enabled", havingValue = "true", matchIfMissing = true)
    WorkerPort workerAdapter(WorkerRepository workerRepository, EntityManager entityManager) {
        return new WorkerAdapter(workerRepository, entityManager);
    }

    @Bean
    @ConditionalOnProperty(name = "postgres.enabled", havingValue = "false")
    WorkerPort noopWorkerAdapter() {
        return new NoOpWorkerAdapter();
    }

    @Bean
    @ConditionalOnProperty(name = "postgres.enabled", havingValue = "true", matchIfMissing = true)
    OperationPort operationAdapter(OperationRepository operationRepository, EntityManager entityManager) {
        return new OperationAdapter(operationRepository, entityManager);
    }

    @Bean
    @ConditionalOnProperty(name = "postgres.enabled", havingValue = "false")
    OperationPort noopOperationAdapter() {
        return new NoOpOperationAdapter();
    }

    @Bean
    @ConditionalOnProperty(name = "postgres.enabled", havingValue = "true", matchIfMissing = true)
    OutboxPort outboxAdapter(EntityManager entityManager) {
        return new OutboxAdapter(entityManager);
    }

    @Bean
    @ConditionalOnProperty(name = "postgres.enabled", havingValue = "false")
    OutboxPort noopOutboxAdapter() {
        return new NoOpOutboxAdapter();
    }

    @Bean
    @ConditionalOnProperty(name = "postgres.enabled", havingValue = "true", matchIfMissing = true)
    HandlerRoutingPort handlerRoutingAdapter(HandlerRoutingRepository handlerRoutingRepository, EntityManager entityManager) {
        return new HandlerRoutingAdapter(handlerRoutingRepository, entityManager);
    }

    @Bean
    @ConditionalOnProperty(name = "postgres.enabled", havingValue = "false")
    HandlerRoutingPort noopHandlerRoutingAdapter() {
        return new NoOpHandlerRoutingAdapter();
    }

    @Bean
    @ConditionalOnProperty(name = "postgres.enabled", havingValue = "true", matchIfMissing = true)
    SessionsPort sessionsAdapter(SessionsRepository sessionsRepository) {
        return new SessionsAdapter(sessionsRepository);
    }

    @Bean
    @ConditionalOnProperty(name = "postgres.enabled", havingValue = "false")
    SessionsPort noopSessionsAdapter() {
        return new NoOpSessionsAdapter();
    }

    @Bean
    @ConditionalOnProperty(name = "postgres.enabled", havingValue = "true", matchIfMissing = true)
    WriterPort writerAdapter(WriterRepository writerRepository, EntityManager entityManager) {
        return new WriterAdapter(writerRepository, entityManager);
    }

    @Bean
    @ConditionalOnProperty(name = "postgres.enabled", havingValue = "false")
    WriterPort noopWriterAdapter() {
        return new NoOpWriterAdapter();
    }

    @Bean
    @ConditionalOnProperty(name = "postgres.enabled", havingValue = "true", matchIfMissing = true)
    AccessHashPort accessHashAdapter(AccessHashRepository accessHashRepository) {
        return new AccessHashAdapter(accessHashRepository);
    }

    @Bean
    @ConditionalOnProperty(name = "postgres.enabled", havingValue = "false")
    AccessHashPort noopAccessHashAdapter() {
        return new NoOpAccessHashAdapter();
    }
}
