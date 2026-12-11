package com.torin.manager.service.integration;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import com.torin.manager.common.exception.ResourceNotFoundException;
import com.torin.manager.dto.HandlerActualState;
import com.torin.manager.dto.HandlerDesiredState;
import com.torin.manager.dto.HandlerDto;
import com.torin.manager.dto.HandlerViewDto;
import com.torin.manager.dto.WorkerStatus;
import com.torin.manager.jpa.entity.Handler;
import com.torin.manager.jpa.entity.HandlerRouting;
import com.torin.manager.jpa.entity.Session;
import com.torin.manager.jpa.entity.Worker;
import com.torin.manager.jpa.repository.HandlerRepository;
import com.torin.manager.jpa.repository.HandlerRoutingRepository;
import com.torin.manager.jpa.repository.SessionsRepository;
import com.torin.manager.jpa.repository.WorkerRepository;
import com.torin.manager.jpa.service.HandlerService;

import jakarta.persistence.EntityManager;

class HandlerServiceTest extends AbstractPostgresIT {

        @Autowired
        private HandlerService handlerService;

        @Autowired
        private HandlerRepository handlerRepository;

        @Autowired
        private WorkerRepository workerRepository;

        @Autowired
        private HandlerRoutingRepository handlerRoutingRepository;

        @Autowired
        private SessionsRepository sessionsRepository;

        @Autowired
        private EntityManager entityManager;

        @Transactional
        @ParameterizedTest
        @EnumSource(value = HandlerActualState.class, names = { "STOPPING", "STARTING", "STOPPED" })
        void shouldSetOperationInProgressByActualState(
                        HandlerActualState actualState) {
                String phone = "79999999999";
                Worker worker = new Worker();
                worker.setWorkerId("worker-1");
                worker.setStatus(WorkerStatus.ONLINE);
                worker.setCapacity(5);
                worker.setHostname("internal");
                workerRepository.save(worker);

                Session session = new Session();
                session.setPhone(phone);
                sessionsRepository.save(session);

                Handler handler = new Handler();
                handler.setApiId(123L);
                handler.setHash("hash");
                handler.setPhone(phone);
                handler.setActualState(actualState);
                handler.setDesiredState(HandlerDesiredState.STOPPED);
                handlerRepository.save(handler);

                HandlerRouting routing = new HandlerRouting();
                routing.setHandler(handler);
                routing.setWorker(worker);
                handlerRoutingRepository.save(routing);

                entityManager.flush();
                entityManager.clear();
                // when
                List<HandlerViewDto> result = handlerService.findAllWithRouting();

                // then
                assertThat(result).hasSize(1);

                HandlerViewDto dto = result.getFirst();

                assertThat(dto.getOperationInProgress()).isEqualTo(actualState == HandlerActualState.STOPPING
                                || actualState == HandlerActualState.STARTING);
        }

        @Transactional
        @Test
        void findBiIdTest() {
                String phone = "79999999999";

                Session session = new Session();
                session.setPhone(phone);
                sessionsRepository.save(session);

                Handler handler = new Handler();
                handler.setApiId(123L);
                handler.setHash("hash");
                handler.setPhone(phone);
                handlerRepository.save(handler);

                HandlerDto dto = handlerService.findById(handler.getId());

                assertThat(dto.getPhone()).isEqualTo(phone);
        }

        @Test
        void shouldThrowHandlerNotFoundException() {
                Throwable exception = catchThrowable(
                                () -> handlerService.findById(1L));

                assertThat(exception)
                                .isInstanceOf(ResourceNotFoundException.class);

                assertThat(exception.getMessage())
                                .contains("Handler");
        }

        @Test
        @Transactional
        void addHandlerTest() {
                String phone = "79999999999";

                Session session = new Session();
                session.setPhone(phone);
                sessionsRepository.save(session);

                HandlerDto handler = new HandlerDto();
                handler.setApiId(123L);
                handler.setHash("hash");
                handler.setPhone(phone);

                HandlerDto dto = handlerService.addHandler(handler);

                assertThat(dto.getId()).isNotNull();
                assertThat(dto.getPhone()).isEqualTo(phone);
        }

        @Test
        @Transactional
        void shouldDeleteHandler() {
                String phone = "79999999999";

                Session session = new Session();
                session.setPhone(phone);
                sessionsRepository.save(session);

                Handler handler = new Handler();
                handler.setApiId(123L);
                handler.setHash("hash");
                handler.setPhone(phone);
                handlerRepository.save(handler);
                long id = handler.getId();

                handlerService.deleteById(id);

                assertThat(handlerRepository.findById(id)).isEmpty();
        }

        @Test
        @Transactional
        void shouldUpdateHandler() {
                String phone = "79999999999";

                Session session = new Session();
                session.setPhone(phone);
                sessionsRepository.save(session);

                Handler handler = new Handler();
                handler.setApiId(123L);
                handler.setHash("hash");
                handler.setPhone(phone);
                handlerRepository.save(handler);
                long id = handler.getId();

                HandlerDto dto = new HandlerDto();
                dto.setId(id);
                dto.setApiId(456L);
                dto.setActualState(HandlerActualState.RUNNING);

                handlerService.updateHandler(id, dto);
                assertThat(handlerRepository.findById(id))
                                .isPresent()
                                .get()
                                .extracting(Handler::getApiId)
                                .isEqualTo(dto.getApiId());
        }

        @Test
        @Transactional
        void shouldIncrementCountGroup() {
                String phone = "79999999999";

                Session session = new Session();
                session.setPhone(phone);
                sessionsRepository.save(session);

                Handler handler = new Handler();
                handler.setApiId(123L);
                handler.setHash("hash");
                handler.setPhone(phone);
                handlerRepository.saveAndFlush(handler);

                int oldVal = handler.getCountGroup();

                int rows = handlerService.updateCountGroupByIdIncrement(handler.getId());

                assertThat(rows).isEqualTo(1);

                entityManager.clear();

                Handler updated = handlerRepository.findById(handler.getId())
                                .orElseThrow();

                assertThat(updated.getCountGroup())
                                .isEqualTo(oldVal + 1);
        }

        @Transactional
        @ParameterizedTest
        @CsvSource({
                        "455, 454",
                        "0, 0"
        })
        void shouldDecrementCountGroup(int oldVal, int newVal) {
                String phone = "79999999999";

                Session session = new Session();
                session.setPhone(phone);
                sessionsRepository.save(session);

                Handler handler = new Handler();
                handler.setApiId(123L);
                handler.setHash("hash");
                handler.setCountGroup(oldVal);
                handler.setPhone(phone);
                handlerRepository.saveAndFlush(handler);

                handlerService.updateCountGroupByIdDecrement(handler.getId());

                entityManager.clear();

                Handler updated = handlerRepository.findById(handler.getId())
                                .orElseThrow();

                assertThat(updated.getCountGroup())
                                .isEqualTo(newVal);
        }
}
