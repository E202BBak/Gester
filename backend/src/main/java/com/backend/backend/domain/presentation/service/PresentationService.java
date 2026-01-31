package com.backend.backend.domain.presentation.service;

import com.backend.backend.domain.auth.entity.Account;
import com.backend.backend.domain.presentation.dto.PresentationDto;
import com.backend.backend.domain.presentation.entity.Presentation;
import com.backend.backend.domain.presentation.repository.PresentationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PresentationService {

    private final PresentationRepository presentationRepository;

    public List<PresentationDto.SimpleResponse> findAllByAccountId(Long accountId) {
        return presentationRepository.findByAccountId(accountId).stream()
                .map(PresentationDto.SimpleResponse::from)
                .collect(Collectors.toList());
    }

    public PresentationDto.Response findById(Long id) {
        Presentation presentation = presentationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Presentation not found with id: " + id));
        return PresentationDto.Response.from(presentation);
    }

    @Transactional
    public PresentationDto.Response create(Long accountId, PresentationDto.CreateRequest request) {
        Account account = Account.builder().id(accountId).build();

        Presentation presentation = Presentation.builder()
                .account(account)
                .title(request.getTitle())
                .createdAt(LocalDateTime.now())
                .build();

        presentationRepository.save(presentation);
        return PresentationDto.Response.from(presentation);
    }

    @Transactional
    public PresentationDto.Response update(Long id, PresentationDto.UpdateRequest request) {
        Presentation existingPresentation = presentationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Presentation not found with id: " + id));

        Presentation updatedPresentation = Presentation.builder()
                .id(id)
                .account(existingPresentation.getAccount())
                .title(request.getTitle())
                .startedAt(request.getStartedAt())
                .endedAt(request.getEndedAt())
                .createdAt(existingPresentation.getCreatedAt())
                .build();

        presentationRepository.save(updatedPresentation);
        return PresentationDto.Response.from(updatedPresentation);
    }

    @Transactional
    public PresentationDto.Response start(Long id) {
        Presentation presentation = presentationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Presentation not found with id: " + id));

        Presentation startedPresentation = Presentation.builder()
                .id(id)
                .account(presentation.getAccount())
                .title(presentation.getTitle())
                .startedAt(LocalDateTime.now())
                .endedAt(presentation.getEndedAt())
                .createdAt(presentation.getCreatedAt())
                .build();

        presentationRepository.save(startedPresentation);
        return PresentationDto.Response.from(startedPresentation);
    }

    @Transactional
    public PresentationDto.Response end(Long id) {
        Presentation presentation = presentationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Presentation not found with id: " + id));

        Presentation endedPresentation = Presentation.builder()
                .id(id)
                .account(presentation.getAccount())
                .title(presentation.getTitle())
                .startedAt(presentation.getStartedAt())
                .endedAt(LocalDateTime.now())
                .createdAt(presentation.getCreatedAt())
                .build();

        presentationRepository.save(endedPresentation);
        return PresentationDto.Response.from(endedPresentation);
    }

    @Transactional
    public void delete(Long id) {
        if (!presentationRepository.existsById(id)) {
            throw new IllegalArgumentException("Presentation not found with id: " + id);
        }
        presentationRepository.deleteById(id);
    }
}