package com.backend.backend.domain.presentation.service;

import com.backend.backend.domain.presentation.dto.PresentationScriptDto;
import com.backend.backend.domain.presentation.entity.Presentation;
import com.backend.backend.domain.presentation.entity.PresentationScript;
import com.backend.backend.domain.presentation.repository.PresentationRepository;
import com.backend.backend.domain.presentation.repository.PresentationScriptRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PresentationScriptService {

    private final PresentationScriptRepository presentationScriptRepository;
    private final PresentationRepository presentationRepository;

    public PresentationScriptDto.Response findById(Long id) {
        PresentationScript script = presentationScriptRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("PresentationScript not found with id: " + id));
        return PresentationScriptDto.Response.from(script);
    }

    public List<PresentationScriptDto.Response> findByPresentationId(Long presentationId) {
        return presentationScriptRepository.findByPresentationId(presentationId).stream()
                .map(PresentationScriptDto.Response::from)
                .collect(Collectors.toList());
    }

    public PresentationScriptDto.Response findLatestByPresentationId(Long presentationId) {
        PresentationScript script = presentationScriptRepository.findLatestByPresentationId(presentationId)
                .orElseThrow(() -> new IllegalArgumentException("No script found for presentation: " + presentationId));
        return PresentationScriptDto.Response.from(script);
    }

    @Transactional
    public PresentationScriptDto.Response create(PresentationScriptDto.CreateRequest request) {
        Presentation presentation = presentationRepository.findById(request.getPresentationId())
                .orElseThrow(() -> new IllegalArgumentException("Presentation not found with id: " + request.getPresentationId()));

        List<PresentationScript> existingScripts = presentationScriptRepository.findByPresentationId(request.getPresentationId());
        int nextVersion = existingScripts.isEmpty() ? 1 : existingScripts.size() + 1;

        PresentationScript script = PresentationScript.builder()
                .presentation(presentation)
                .scriptText(request.getScriptText())
                .version(nextVersion)
                .createdAt(LocalDateTime.now())
                .build();

        presentationScriptRepository.save(script);
        return PresentationScriptDto.Response.from(script);
    }

    @Transactional
    public PresentationScriptDto.Response update(Long id, PresentationScriptDto.UpdateRequest request) {
        PresentationScript existingScript = presentationScriptRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("PresentationScript not found with id: " + id));

        PresentationScript updatedScript = PresentationScript.builder()
                .id(id)
                .presentation(existingScript.getPresentation())
                .scriptText(request.getScriptText() != null ? request.getScriptText() : existingScript.getScriptText())
                .version(existingScript.getVersion())
                .createdAt(existingScript.getCreatedAt())
                .build();

        presentationScriptRepository.save(updatedScript);
        return PresentationScriptDto.Response.from(updatedScript);
    }

    @Transactional
    public void delete(Long id) {
        if (!presentationScriptRepository.existsById(id)) {
            throw new IllegalArgumentException("PresentationScript not found with id: " + id);
        }
        presentationScriptRepository.deleteById(id);
    }
}