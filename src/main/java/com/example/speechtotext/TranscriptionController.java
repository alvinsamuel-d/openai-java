
package com.example.speechtotext;

import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.core.MultipartField;
import com.openai.models.audio.transcriptions.TranscriptionCreateParams;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Map;

@RestController
@CrossOrigin(origins = {
    "http://localhost:5173",
    "http://127.0.0.1:5173"
})
public class TranscriptionController {

    private final OpenAIClient client =
            OpenAIOkHttpClient.fromEnv();

    @PostMapping("/transcribe")
    public Map<String, String> transcribe(
            @RequestParam("file") MultipartFile file)
            throws Exception {

        if (file.isEmpty()) {
            throw new IllegalArgumentException(
                "Upload an audio file"
            );
        }

        String filename = file.getOriginalFilename();

        if (filename == null || filename.isBlank()) {
            filename = "recording.webm";
        }

        InputStream audioStream =
                new ByteArrayInputStream(file.getBytes());

        TranscriptionCreateParams params =
                TranscriptionCreateParams.builder()
                    .file(
                        MultipartField.<InputStream>builder()
                            .value(audioStream)
                            .filename(filename)
                            .build()
                    )
                    .model("gpt-transcribe")
                    .build();

        var result = client.audio()
                .transcriptions()
                .create(params);

        return Map.of(
            "text",
            result.asTranscription().text()
        );
    }
}
