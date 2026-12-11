package com.torin.writer.kafka.consumer;

import java.util.List;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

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
import com.torin.writer.kafka.service.KafkaToDbService;

@Component
@ConditionalOnProperty(name = "kafka.enabled", havingValue = "true", matchIfMissing = true)
public class KafkaToDbConsumer {
    private final KafkaToDbService kafkaToDbService;

    public KafkaToDbConsumer(KafkaToDbService kafkaToDbService) {
        this.kafkaToDbService = kafkaToDbService;
    }

    @KafkaListener(topics = "${kafka-to-db.topics.user.name}", groupId = "${kafka-to-db.topics.user.group-id}", concurrency = "${kafka-to-db.topics.user.concurrency}", id = "kafkaToDbUserListener", autoStartup = "false", containerFactory = "kafkaToDbContainerFactory")
    public void listenUser(List<ConsumerRecord<String, String>> records, Acknowledgment ack)
            throws Exception {
        kafkaToDbService.process(records, ack, UserDto.class);
    }

    @KafkaListener(topics = "${kafka-to-db.topics.chat.name}", groupId = "${kafka-to-db.topics.chat.group-id}", concurrency = "${kafka-to-db.topics.chat.concurrency}", id = "kafkaToDbChatListener", autoStartup = "false", containerFactory = "kafkaToDbContainerFactory")
    public void listenChat(List<ConsumerRecord<String, String>> records, Acknowledgment ack)
            throws Exception {
        kafkaToDbService.process(records, ack, ChatDto.class);
    }

    @KafkaListener(topics = "${kafka-to-db.topics.admin-chats.name}", groupId = "${kafka-to-db.topics.admin-chats.group-id}", concurrency = "${kafka-to-db.topics.admin-chats.concurrency}", id = "kafkaToDbAdminChatsListener", autoStartup = "false", containerFactory = "kafkaToDbContainerFactory")
    public void listenAdminChats(List<ConsumerRecord<String, String>> records, Acknowledgment ack)
            throws Exception {
        kafkaToDbService.process(records, ack, AdminChatDto.class);
    }

    @KafkaListener(topics = "${kafka-to-db.topics.gifts.name}", groupId = "${kafka-to-db.topics.gifts.group-id}", concurrency = "${kafka-to-db.topics.gifts.concurrency}", id = "kafkaToDbGiftsListener", autoStartup = "false", containerFactory = "kafkaToDbContainerFactory")
    public void listenGifts(List<ConsumerRecord<String, String>> records, Acknowledgment ack)
            throws Exception {
        kafkaToDbService.process(records, ack, GiftsDto.class);
    }

    @KafkaListener(topics = "${kafka-to-db.topics.reactions.name}", groupId = "${kafka-to-db.topics.reactions.group-id}", concurrency = "${kafka-to-db.topics.reactions.concurrency}", id = "kafkaToDbReactionsListener", autoStartup = "false", containerFactory = "kafkaToDbContainerFactory")
    public void listenReactions(List<ConsumerRecord<String, String>> records, Acknowledgment ack)
            throws Exception {
        kafkaToDbService.process(records, ack, ReactionDto.class);
    }

    @KafkaListener(topics = "${kafka-to-db.topics.reactions-general.name}", groupId = "${kafka-to-db.topics.reactions-general.group-id}", concurrency = "${kafka-to-db.topics.reactions-general.concurrency}", id = "kafkaToDbReactionsGeneralListener", autoStartup = "false", containerFactory = "kafkaToDbContainerFactory")
    public void listenReactionsGeneral(List<ConsumerRecord<String, String>> records, Acknowledgment ack)
            throws Exception {
        kafkaToDbService.process(records, ack, ReactionsGeneralDto.class);
    }

    @KafkaListener(topics = "${kafka-to-db.topics.messages.name}", groupId = "${kafka-to-db.topics.messages.group-id}", concurrency = "${kafka-to-db.topics.messages.concurrency}", id = "kafkaToDbMessagesListener", autoStartup = "false", containerFactory = "kafkaToDbContainerFactory")
    public void listenMessages(List<ConsumerRecord<String, String>> records, Acknowledgment ack)
            throws Exception {
        kafkaToDbService.process(records, ack, MessageDto.class);
    }

    @KafkaListener(topics = "${kafka-to-db.topics.messages-properties.name}", groupId = "${kafka-to-db.topics.messages-properties.group-id}", concurrency = "${kafka-to-db.topics.messages-properties.concurrency}", id = "kafkaToDbMessagesPropListener", autoStartup = "false", containerFactory = "kafkaToDbContainerFactory")
    public void listenMessagesProp(List<ConsumerRecord<String, String>> records, Acknowledgment ack)
            throws Exception {
        kafkaToDbService.process(records, ack, MessagesPropertiesDto.class);
    }

    @KafkaListener(topics = "${kafka-to-db.topics.messages-entities.name}", groupId = "${kafka-to-db.topics.messages-entities.group-id}", concurrency = "${kafka-to-db.topics.messages-entities.concurrency}", id = "kafkaToDbMessagesEntitListener", autoStartup = "false", containerFactory = "kafkaToDbContainerFactory")
    public void listenMessagesEntet(List<ConsumerRecord<String, String>> records, Acknowledgment ack)
            throws Exception {
        kafkaToDbService.process(records, ack, MessagesEntitiesDto.class);
    }

    @KafkaListener(topics = "${kafka-to-db.topics.task-chats.name}", groupId = "${kafka-to-db.topics.task-chats.group-id}", concurrency = "${kafka-to-db.topics.task-chats.concurrency}", id = "kafkaToDbTaskChatsListener", autoStartup = "false", containerFactory = "kafkaToDbContainerFactory")
    public void listenTaskChats(List<ConsumerRecord<String, String>> records, Acknowledgment ack)
            throws Exception {
        kafkaToDbService.process(records, ack, TaskChatDto.class);
    }

    @KafkaListener(topics = "${kafka-to-db.topics.word-group-all.name}", groupId = "${kafka-to-db.topics.word-group-all.group-id}", concurrency = "${kafka-to-db.topics.word-group-all.concurrency}", id = "kafkaToDbWordGroupAllListener", autoStartup = "false", containerFactory = "kafkaToDbContainerFactory")
    public void listenWordGroupAll(List<ConsumerRecord<String, String>> records, Acknowledgment ack)
            throws Exception {
        kafkaToDbService.process(records, ack, WordGroupAllDto.class);
    }
}