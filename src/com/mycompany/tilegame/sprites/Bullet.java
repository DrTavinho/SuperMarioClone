package com.mycompany.tilegame.sprites;

import com.mycompany.graphics.Animation;

public class Bullet extends Creature {

    public Bullet(Animation left, Animation right,
        Animation deadLeft, Animation deadRight)
    {
        super(left, right, deadLeft, deadRight);
    }


    public float getMaxSpeed() {
        return 0.2f;
    }


    public boolean isFlying() {
        return isAlive();
    }

}
