package com.mycompany.tilegame.sprites;

import com.mycompany.graphics.Animation;

public class Goomba extends Creature {

    public Goomba(Animation left, Animation right,
        Animation deadLeft, Animation deadRight)
    {
        super(left, right, deadLeft, deadRight);
    }


    public float getMaxSpeed() {
        return 0.05f;
    }

}
