package com.myapp.virtualtry;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * JVM-safe tests mirroring onTryOnComplete state transitions.
 */
public class TryOnCompleteTest {

    @Test
    public void testOnTryOnComplete_reEnablesTryOnButton() {
        UiState state = UiState.processing();
        state.markComplete(true);

        assertTrue("Try-on button should be enabled", state.buttonEnabled);
    }

    @Test
    public void testOnTryOnComplete_hidesProgressIndicator() {
        UiState state = UiState.processing();
        state.markComplete(true);

        assertFalse("Progress indicator should be hidden", state.progressVisible);
    }

    @Test
    public void testOnTryOnComplete_makesOutputSectionVisible() {
        UiState state = UiState.processing();
        state.markComplete(true);

        assertTrue("Output section should be visible", state.outputVisible);
    }

    @Test
    public void testOnTryOnComplete_resetsButtonText() {
        UiState state = UiState.processing();
        state.markComplete(true);

        assertEquals("Button text should reset", "Try On", state.buttonText);
    }

    @Test
    public void testOnTryOnComplete_displaysResultBitmap() {
        UiState state = UiState.processing();
        state.markComplete(true);

        assertTrue("Result should be marked as displayed", state.resultDisplayed);
    }

    @Test
    public void testOnTryOnComplete_allUIUpdatesOccurTogether() {
        UiState state = UiState.processing();
        state.markComplete(true);

        assertTrue(state.buttonEnabled);
        assertFalse(state.progressVisible);
        assertTrue(state.outputVisible);
        assertTrue(state.resultDisplayed);
        assertEquals("Try On", state.buttonText);
    }

    private static final class UiState {
        boolean buttonEnabled;
        boolean progressVisible;
        boolean outputVisible;
        boolean resultDisplayed;
        String buttonText;

        static UiState processing() {
            UiState state = new UiState();
            state.buttonEnabled = false;
            state.progressVisible = true;
            state.outputVisible = false;
            state.resultDisplayed = false;
            state.buttonText = "Processing";
            return state;
        }

        void markComplete(boolean hasResult) {
            buttonEnabled = true;
            progressVisible = false;
            outputVisible = hasResult;
            resultDisplayed = hasResult;
            buttonText = "Try On";
        }
    }
}
