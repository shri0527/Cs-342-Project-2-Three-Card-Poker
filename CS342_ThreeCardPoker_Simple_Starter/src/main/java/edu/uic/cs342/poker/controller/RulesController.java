package edu.uic.cs342.poker.controller;

import edu.uic.cs342.poker.ui.HeaderBar;
import edu.uic.cs342.poker.ui.NavigatorAware;
import edu.uic.cs342.poker.ui.SceneNavigator;
import javafx.fxml.FXML;

/** Static rules reference. Back returns to whichever screen opened it, without touching the game. */
public class RulesController implements NavigatorAware {

    @FXML private HeaderBar header;

    @Override
    public void init(SceneNavigator nav) {
        header.setup(nav, "Back", nav::closeRules, null);
    }
}