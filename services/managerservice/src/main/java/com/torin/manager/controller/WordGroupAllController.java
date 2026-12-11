package com.torin.manager.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.torin.manager.dto.PatchLastHandleRequest;
import com.torin.manager.dto.WordGroupAllDto;
import com.torin.manager.jpa.service.WordGroupAllService;

@RestController
@RequestMapping("api/v1/word-group-all")
public class WordGroupAllController {
    @Autowired
    private WordGroupAllService wordGroupAllService;

    @GetMapping("/by-id-group/{idGroup}")
    public ResponseEntity<WordGroupAllDto> getWordGroupAllByIdGroup(
            @PathVariable Long idGroup) {
        return wordGroupAllService.findByIdGroup(idGroup).map(x -> ResponseEntity.ok(x))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/batch")
    public List<WordGroupAllDto> getBatch(
            @RequestParam Long handlersId,
            @RequestParam Long offsetId,
            @RequestParam Long limit) {
        return wordGroupAllService.findBatchByHandlerId(handlersId, offsetId, limit);
    }

    @GetMapping("/by-id-group/{idGroup}/by-handlers-id/{handlersId}")
    public ResponseEntity<WordGroupAllDto> getWordGroupAllByIdGroupAndHandlersId(
            @PathVariable Long idGroup,
            @PathVariable Long handlersId) {
        return wordGroupAllService.findByIdGroupAndHandlersId(idGroup, handlersId).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/by-hash/{hashGroup}/by-handlers-id/{handlersId}")
    public ResponseEntity<WordGroupAllDto> getWordGroupAllByHashGroupAndHandlersId(
            @PathVariable String hashGroup,
            @PathVariable Long handlersId) {
        return wordGroupAllService.findByHashGroupAndHandlersId(hashGroup, handlersId).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void wordGroupAllDeleteById(@PathVariable Long id) {
        wordGroupAllService.deleteById(id);
    }

    @PostMapping
    public ResponseEntity<WordGroupAllDto> postWordGroupAll(@RequestBody WordGroupAllDto wordGroupAllDto) {
        WordGroupAllDto result = wordGroupAllService.addWordGroupAll(wordGroupAllDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @PostMapping("/prehandle-new-chat")
    public ResponseEntity<WordGroupAllDto> postWordGroupAllPrehandleNewChat(
            @RequestBody WordGroupAllDto wordGroupAllDto) {
                WordGroupAllDto result = wordGroupAllService.addWordGroupAllNew(wordGroupAllDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @PutMapping("/{id}")
    public ResponseEntity<WordGroupAllDto> putWordGroupAll(@PathVariable Long id,
            @RequestBody WordGroupAllDto wordGroupAllDto) {
        if (!wordGroupAllDto.getId().equals(id)) {
            return ResponseEntity.badRequest().build();
        }
        WordGroupAllDto result = wordGroupAllService.updateWordGroupAll(id, wordGroupAllDto);
        return ResponseEntity.ok(result);
    }

    @PatchMapping("/{id}/last-handle")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void patchLastHandle(
            @PathVariable Long id,
            @RequestBody PatchLastHandleRequest lastHandleRequest) {
        wordGroupAllService.updateWGALastHandle(id, lastHandleRequest.lastHandle());
    }

    @PatchMapping("/{id}/recalculate-hand-sr-dp")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateHandlersIdAndTSRAndTDP(@PathVariable Long id,
            @RequestBody WordGroupAllDto wordGroupAllDto) {

        wordGroupAllService.updateWGAHandlersIdAndTotalSRAndTotalDP(id, wordGroupAllDto);
    }
}
