package com.torin.writer.jdbc.port;

import java.sql.SQLException;
import java.util.List;

import com.torin.writer.dto.AdminChatDto;
import com.torin.writer.dto.BatchResultDto;
import com.torin.writer.dto.BatchResultUser;
import com.torin.writer.dto.BatchResultWordGroupAll;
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

public interface BatchRepositoryPort {

    public BatchResultUser userBatchWrite(List<UserDto> users) throws SQLException;

    public BatchResultWordGroupAll wordGroupAllBatchWrite(List<WordGroupAllDto> wordGroupAllDtos) throws SQLException;

    public BatchResultDto chatBatchWrite(List<ChatDto> chats) throws SQLException;

    public BatchResultDto adminChatsBatchWrite(List<AdminChatDto> adminChats) throws SQLException;

    public BatchResultDto giftsBatchWrite(List<GiftsDto> gifts) throws SQLException;

    public BatchResultDto reactionsBatchWrite(List<ReactionDto> batch) throws SQLException;

    public BatchResultDto reactionsGeneralBatchWrite(List<ReactionsGeneralDto> reactions) throws SQLException;

    public BatchResultDto messagesBatchWrite(List<MessageDto> channels) throws SQLException;

    public BatchResultDto messagesPropBatchWrite(List<MessagesPropertiesDto> mesProp) throws SQLException;

    public BatchResultDto messagesEntitiesBatchWrite(List<MessagesEntitiesDto> mesEntet) throws SQLException;

    public BatchResultDto taskChatsBatchWrite(List<TaskChatDto> taskChats) throws SQLException;
}
