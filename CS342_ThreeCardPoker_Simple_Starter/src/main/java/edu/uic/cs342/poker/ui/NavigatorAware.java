package edu.uic.cs342.poker.ui;

/**
 * Implemented by screen controllers that need to navigate or read the shared GameService.
 * SceneNavigator calls init(...) right after the FXML has loaded, so all @FXML fields are ready.
 */
public interface NavigatorAware {
    void init(SceneNavigator navigator);
}