package com.backend.backend.domain.presentation.service;

import com.backend.backend.domain.presentation.dto.PresentationAudioDto;
import com.backend.backend.domain.presentation.entity.Presentation;
import com.backend.backend.domain.presentation.entity.PresentationAudio;
import com.backend.backend.domain.presentation.repository.PresentationAudioRepository;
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
public class PresentationAudioService {

    private final PresentationAudioRepository presentationAudioRepository;
    private final PresentationRepository presentationRepository;

    public PresentationAudioDto.Response findById(Long id) {
        PresentationAudio audio = presentationAudioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("PresentationAudio not found with id: " + id));
        return PresentationAudioDto.Response.from(audio);
    }

    public List<PresentationAudioDto.Response> findByPresentationId(Long presentationId) {
        return presentationAudioRepository.findByPresentationId(presentationId).stream()
                .map(PresentationAudioDto.Response::from)
                .collect(Collectors.toList());
    }

    public PresentationAudioDto.Response findLatestByPresentationId(Long presentationId) {
        PresentationAudio audio = presentationAudioRepository.findLatestByPresentationId(presentationId)
                .orElseThrow(() -> new IllegalArgumentException("No audio found for presentation: " + presentationId));
        return PresentationAudioDto.Response.from(audio);
    }

    @Transactional
    public PresentationAudioDto.Response create(PresentationAudioDto.CreateRequest request) {
        Presentation presentation = presentationRepository.findById(request.getPresentationId())
                .orElseThrow(() -> new IllegalArgumentException("Presentation not found with id: " + request.getPresentationId()));

        PresentationAudio audio = PresentationAudio.builder()
                .presentation(presentation)
                .s3Key(request.getS3Key())
                .durationMs(request.getDurationMs())
                .sampleRate(request.getSampleRate())
                .createdAt(LocalDateTime.now())
                .build();

        presentationAudioRepository.save(audio);
        return PresentationAudioDto.Response.from(audio);
    }

    @Transactional
    public PresentationAudioDto.Response update(Long id, PresentationAudioDto.UpdateRequest request) {
        PresentationAudio existingAudio = presentationAudioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("PresentationAudio not found with id: " + id));

        PresentationAudio updatedAudio = PresentationAudio.builder()
                .id(id)
                .presentation(existingAudio.getPresentation())
                .s3Key(request.getS3Key() != null ? request.getS3Key() : existingAudio.getS3Key())
                .durationMs(request.getDurationMs() != null ? request.getDurationMs() : existingAudio.getDurationMs())
                .sampleRate(request.getSampleRate() != null ? request.getSampleRate() : existingAudio.getSampleRate())
                .createdAt(existingAudio.getCreatedAt())
                .build();

        presentationAudioRepository.save(updatedAudio);
        return PresentationAudioDto.Response.from(updatedAudio);
    }

    @Transactional
    public void delete(Long id) {
        if (!presentationAudioRepository.existsById(id)) {
            throw new IllegalArgumentException("PresentationAudio not found with id: " + id);
        }
        presentationAudioRepository.deleteById(id);
    }
}