package com.olympus.quiz;

import com.olympus.quiz.audio.RetroSoundEngine;
import com.olympus.quiz.model.DifficultyLevel;
import org.junit.jupiter.api.Test;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.*;

class AudioTrackTest {

    @Test
    void mapsEachDifficultyLevelToItsPhaseWavTrack() {
        assertEquals(RetroSoundEngine.BgmTrack.LEVEL_1, RetroSoundEngine.BgmTrack.forLevel(DifficultyLevel.EASY));
        assertEquals(RetroSoundEngine.BgmTrack.LEVEL_2, RetroSoundEngine.BgmTrack.forLevel(DifficultyLevel.MEDIUM));
        assertEquals(RetroSoundEngine.BgmTrack.LEVEL_3, RetroSoundEngine.BgmTrack.forLevel(DifficultyLevel.HARD));
    }

    @Test
    void allFourWavTracksAreBundledAndReadableByAudioSystem() throws Exception {
        for (RetroSoundEngine.BgmTrack track : RetroSoundEngine.BgmTrack.values()) {
            try (InputStream stream = RetroSoundEngine.openTrackStream(track)) {
                assertNotNull(stream, "Missing bundled WAV resource: " + track.getFileName());
                try (AudioInputStream ais = AudioSystem.getAudioInputStream(stream)) {
                    assertTrue(ais.getFrameLength() > 0, "Empty WAV track: " + track.getFileName());
                    assertEquals(16, ais.getFormat().getSampleSizeInBits(), "Expected 16-bit PCM WAV: " + track.getFileName());
                }
            }
        }
    }
}
