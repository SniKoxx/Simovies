/* ******************************************************
 * Simovies - Eurobot 2015 Robomovies Simulator.
 * Copyright (C) 2014 <Binh-Minh.Bui-Xuan@ens-lyon.org>.
 * GPL version>=3 <http://www.gnu.org/licenses/>.
 * $Id: algorithms/BrainCanevas.java 2014-10-19 buixuan.
 * ******************************************************/
package algorithms;

import robotsimulator.Brain;
import characteristics.IFrontSensorResult;
import characteristics.Parameters;

public class BrainCanevas extends Brain {
    private static enum Task {
        TURN, MOVE
    }

    private static double ANGLE_PRECISION = 0.001;
    private static double RIGHT_TURN_ANGLE = 0.5 * Math.PI;

    private Task task;
    private double oldAngle;

    public BrainCanevas() {
        super();
    }

    public void activate() {
        // ---PARTIE A MODIFIER/ECRIRE---//
        task = Task.MOVE;
        oldAngle = getHeading();
    }

    public void step() {
        // ---PARTIE A MODIFIER/ECRIRE---//
        switch (task) {
            case TURN:
                if (isSameDirection(getHeading(), oldAngle + RIGHT_TURN_ANGLE)) {
                    task = Task.MOVE;
                } else {
                    stepTurn(Parameters.Direction.RIGHT);
                }
                break;
            case MOVE:
                if (detectFront().getObjectType() == IFrontSensorResult.Types.WALL) {
                    task = Task.TURN;
                    oldAngle = getHeading();
                } else {
                    move();
                }
                break;

            default:
                break;
        }
    }

    private boolean isSameDirection(double dir1, double dir2) {
        return Math.abs(normalize(dir1) - normalize(dir2)) < ANGLE_PRECISION;
    }

    private double normalize(double dir) {
        double res = dir;
        while (res < 0)
            res += 2 * Math.PI;
        while (res >= 2 * Math.PI)
            res -= 2 * Math.PI;
        return res;
    }
}
