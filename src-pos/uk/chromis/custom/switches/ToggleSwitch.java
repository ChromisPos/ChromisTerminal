package uk.chromis.custom.switches;

import javafx.animation.FillTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.Parent;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 *
 * @author John
 */
public class ToggleSwitch extends Parent {

    private boolean animating = false;

    private final TranslateTransition translateAnimation = new TranslateTransition(Duration.seconds(0.25));
    private final FillTransition fillAnimation = new FillTransition(Duration.seconds(0.25));
    private final ParallelTransition animation = new ParallelTransition(translateAnimation, fillAnimation);
    private final Color colorOn = Color.web("#5fca21");
    private Rectangle activeBackground;
    private Circle trigger;

    public final BooleanProperty selected = new SimpleBooleanProperty(false);

    private final LinearGradient onColour = new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
            new Stop[]{new Stop(0, Color.web("#00EF0B")), new Stop(1, Color.web("#006700")), new Stop(2, Color.web("#006700"))});

    private final LinearGradient onColourDisabled = new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
            new Stop[]{new Stop(0, Color.web("#daf0d0")), new Stop(1, Color.web("#9fd783")), new Stop(2, Color.web("#84cc60"))});

    private final LinearGradient offColour = new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
            new Stop[]{new Stop(0, Color.web("#727272")), new Stop(1, Color.web("#d0d0d0"))});

    private final LinearGradient offColourDisabled = new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
            new Stop[]{new Stop(0, Color.web("#dbdede")), new Stop(1, Color.web("#d1d4d5"))});

    private final RadialGradient gradient1 = new RadialGradient(0, 0, 0.1, 0.1, 1, true, CycleMethod.REFLECT, new Stop[]{
        new Stop(0, Color.web("#bab7b2")),
        new Stop(1, Color.web("#e5e4e2"))
    });

    public Boolean isSelected() {
        return selected.getValue();
    }

    public void setSelected(Boolean value) {
        selected.setValue(value);
        animate();
    }

    public void setLayoutX(Double x) {
        setLayoutX(x);
    }

    public void setLayoutY(Double y) {
        setLayoutX(y);
    }

    public void relocate(Double x, Double y) {
        relocate(x, y);
    }

    public void setDisable(Boolean value) {
        setDisabled(value);
        if (value) {
            activeBackground.setStroke(Color.LIGHTGREY);
            activeBackground.setFill(selected.getValue() ? onColourDisabled : offColourDisabled);
            trigger.setStroke(Color.LIGHTGREY);
        } else {
            activeBackground.setStroke(Color.BLACK);
            activeBackground.setFill(selected.getValue() ? onColour : offColour);
            trigger.setStroke(Color.BLACK);
        }
    }

    public ToggleSwitch() {
        super();
        setLayoutX(1);
        setLayoutY(1);
        selected.setValue(false);
        ToggleSwitch();
        animate();
    }

    public ToggleSwitch(Boolean value) {
        super();
        setLayoutX(1);
        setLayoutY(1);
        selected.setValue(value);
        ToggleSwitch();
        animate();
    }

    public ToggleSwitch(int xpos, int ypos) {
        super();
        setLayoutX(xpos);
        setLayoutY(ypos);
        ToggleSwitch();
        animate();
    }

    public ToggleSwitch(int xpos, int ypos, Boolean value) {
        super();
        setLayoutX(xpos);
        setLayoutY(ypos);
        selected.setValue(value);
        ToggleSwitch();
        animate();
    }

    private void ToggleSwitch() {
        activeBackground = new Rectangle(28, 16);
        activeBackground.setFill(offColour);
        activeBackground.setStroke(Color.BLACK);
        activeBackground.setArcWidth(16);
        activeBackground.setArcHeight(16);

        trigger = new Circle(6, 8, 7);
        trigger.setFill(gradient1);
        trigger.setStroke(Color.BLACK);
        translateAnimation.setNode(trigger);
        fillAnimation.setShape(activeBackground);

        getChildren().addAll(activeBackground, trigger);

        setOnMouseClicked(event -> {
            if (animating) {
                animation.stop();
            }
            selected.setValue(!selected.getValue());
            animating = true;
            animate();
        });
    }

    private void animate() {
        translateAnimation.setToX(selected.getValue() ? 15 : 1);
        fillAnimation.setFromValue(selected.getValue() ? Color.GRAY : colorOn);
        fillAnimation.setToValue(selected.getValue() ? colorOn : Color.GRAY);
        activeBackground.setFill(selected.getValue() ? onColour : offColour);
        animation.setOnFinished(e -> {
            animating = false;
            if (selected.getValue()) {
                activeBackground.setFill(this.isDisabled() ? onColourDisabled : onColour);
            } else {
                activeBackground.setFill(this.isDisabled() ? offColourDisabled : offColour);
            }
            activeBackground.setStroke(this.isDisabled() ? Color.GREY : Color.BLACK);
            trigger.setStroke(this.isDisabled() ? Color.GREY : Color.BLACK);
        });
        animation.play();
    }
}
