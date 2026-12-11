package com.torin.writer.kafka.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.torin.writer.dto.AdminChatDto;
import com.torin.writer.dto.ChatDto;
import com.torin.writer.dto.GiftsDto;
import com.torin.writer.dto.MessageDto;
import com.torin.writer.dto.MessagesEntitiesDto;
import com.torin.writer.dto.MessagesPropertiesDto;
import com.torin.writer.dto.ReactionDto;
import com.torin.writer.dto.ReactionsGeneralDto;
import com.torin.writer.dto.TaskChatDto;
import com.torin.writer.dto.UserDto;
import com.torin.writer.dto.WordGroupAllDto;
import com.torin.writer.kafka.batch.buffer.BatchBuffer;
import com.torin.writer.kafka.batch.buffer.BatchBufferRegistry;
import com.torin.writer.kafka.batch.processor.AdminChatsBatchProcessor;
import com.torin.writer.kafka.batch.processor.ChatBatchProcessor;
import com.torin.writer.kafka.batch.processor.GiftsBatchProcessor;
import com.torin.writer.kafka.batch.processor.MessagesBatchProcessor;
import com.torin.writer.kafka.batch.processor.MessagesEntitiesBatchProcessor;
import com.torin.writer.kafka.batch.processor.MessagesPropertiesBatchProcessor;
import com.torin.writer.kafka.batch.processor.ReactionsBatchProcessor;
import com.torin.writer.kafka.batch.processor.ReactionsGeneralBatchProcessor;
import com.torin.writer.kafka.batch.processor.TaskChatsBatchProcessor;
import com.torin.writer.kafka.batch.processor.UserBatchProcessor;
import com.torin.writer.kafka.batch.processor.WordGroupAllBatchProcessor;

@Configuration
@ConditionalOnProperty(name = "kafka.enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(KafkaToDbProperties.class)
public class BatchBufferConfig {
    private final BatchBufferRegistry batchBufferRegistry;

    public BatchBufferConfig(BatchBufferRegistry batchBufferRegistry) {
        this.batchBufferRegistry = batchBufferRegistry;
    }

    @Bean
    public BatchBuffer<UserDto> userBatchBuffer(KafkaToDbProperties props, UserBatchProcessor processor) {
        BatchBuffer<UserDto> buffer = new BatchBuffer<>(props.getTopics().getUser().getSize(), processor);
        batchBufferRegistry.register(UserDto.class, buffer);
        return buffer;
    }

    @Bean
    public BatchBuffer<ChatDto> chatBatchBuffer(KafkaToDbProperties props, ChatBatchProcessor processor) {
        BatchBuffer<ChatDto> buffer = new BatchBuffer<>(props.getTopics().getChat().getSize(), processor);
        batchBufferRegistry.register(ChatDto.class, buffer);
        return buffer;
    }

    @Bean
    public BatchBuffer<AdminChatDto> adminChatsBatchBuffer(KafkaToDbProperties props,
            AdminChatsBatchProcessor processor) {
        BatchBuffer<AdminChatDto> buffer = new BatchBuffer<>(props.getTopics().getAdminChats().getSize(), processor);
        batchBufferRegistry.register(AdminChatDto.class, buffer);
        return buffer;
    }

    @Bean
    public BatchBuffer<GiftsDto> giftsBatchBuffer(KafkaToDbProperties props, GiftsBatchProcessor processor) {
        BatchBuffer<GiftsDto> buffer = new BatchBuffer<>(props.getTopics().getGifts().getSize(), processor);
        batchBufferRegistry.register(GiftsDto.class, buffer);
        return buffer;
    }

    @Bean
    public BatchBuffer<ReactionDto> reactionsBatchBuffer(KafkaToDbProperties props,
            ReactionsBatchProcessor processor) {
        BatchBuffer<ReactionDto> buffer = new BatchBuffer<>(props.getTopics().getReactions().getSize(), processor);
        batchBufferRegistry.register(ReactionDto.class, buffer);
        return buffer;
    }

    @Bean
    public BatchBuffer<ReactionsGeneralDto> reactionsGeneralBatchBuffer(KafkaToDbProperties props,
            ReactionsGeneralBatchProcessor processor) {
        BatchBuffer<ReactionsGeneralDto> buffer = new BatchBuffer<>(props.getTopics().getReactionsGeneral().getSize(),
                processor);
        batchBufferRegistry.register(ReactionsGeneralDto.class, buffer);
        return buffer;
    }

    @Bean
    public BatchBuffer<MessageDto> messagesBatchBuffer(KafkaToDbProperties props, MessagesBatchProcessor processor) {
        BatchBuffer<MessageDto> buffer = new BatchBuffer<>(props.getTopics().getMessages().getSize(), processor);
        batchBufferRegistry.register(MessageDto.class, buffer);
        return buffer;
    }

    @Bean
    public BatchBuffer<MessagesPropertiesDto> messagesPropertiesBatchBuffer(KafkaToDbProperties props,
            MessagesPropertiesBatchProcessor processor) {
        BatchBuffer<MessagesPropertiesDto> buffer = new BatchBuffer<>(
                props.getTopics().getMessagesProperties().getSize(), processor);
        batchBufferRegistry.register(MessagesPropertiesDto.class, buffer);
        return buffer;
    }

    @Bean
    public BatchBuffer<MessagesEntitiesDto> messagesEntitiesBatchBuffer(KafkaToDbProperties props,
            MessagesEntitiesBatchProcessor processor) {
        BatchBuffer<MessagesEntitiesDto> buffer = new BatchBuffer<>(props.getTopics().getMessagesEntities().getSize(),
                processor);
        batchBufferRegistry.register(MessagesEntitiesDto.class, buffer);
        return buffer;
    }

    @Bean
    public BatchBuffer<TaskChatDto> taskChatsBatchBuffer(KafkaToDbProperties props,
            TaskChatsBatchProcessor processor) {
        BatchBuffer<TaskChatDto> buffer = new BatchBuffer<>(props.getTopics().getTaskChats().getSize(), processor);
        batchBufferRegistry.register(TaskChatDto.class, buffer);
        return buffer;
    }

    @Bean
    public BatchBuffer<WordGroupAllDto> wordGroupAllBatchBuffer(KafkaToDbProperties props,
            WordGroupAllBatchProcessor processor) {
        BatchBuffer<WordGroupAllDto> buffer = new BatchBuffer<>(props.getTopics().getWordGroupAll().getSize(),
                processor);
        batchBufferRegistry.register(WordGroupAllDto.class, buffer);
        return buffer;
    }
}
