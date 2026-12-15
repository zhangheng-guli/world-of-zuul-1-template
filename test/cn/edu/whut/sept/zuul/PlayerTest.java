package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PlayerTest
{
    private Player player;
    private Room start;

    @BeforeEach
    public void setUp()
    {
        start = new Room("outside");
        player = new Player("张三", start);
    }

    @Test
    public void startsAtGivenRoom()
    {
        assertSame(start, player.getCurrentRoom());
    }

    @Test
    public void canMoveToAnotherRoom()
    {
        Room lab = new Room("lab");
        player.setCurrentRoom(lab);
        assertSame(lab, player.getCurrentRoom());
    }

    @Test
    public void emptyBagWeighsNothing()
    {
        assertEquals(0, player.getTotalWeight());
    }

    @Test
    public void canCarryUpToTheLimit()
    {
        player.getItems().add(new Item("laptop", 3));
        player.getItems().add(new Item("chair", 5));
        assertEquals(8, player.getTotalWeight());
        assertTrue(player.canCarry(new Item("beer", 2)));
        assertFalse(player.canCarry(new Item("mug", 3)));
    }

    @Test
    public void findItemByName()
    {
        Item laptop = new Item("laptop", 3);
        player.getItems().add(laptop);
        assertSame(laptop, player.findItem("laptop"));
    }
}