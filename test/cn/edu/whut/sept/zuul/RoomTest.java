package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RoomTest
{
    @Test
    public void exitLeadsToNeighbour()
    {
        Room outside = new Room("outside");
        Room lab = new Room("lab");
        outside.setExit("south", lab);
        assertSame(lab, outside.getExit("south"));
    }

    @Test
    public void missingExitReturnsNull()
    {
        Room outside = new Room("outside");
        assertNull(outside.getExit("north"));
    }

    @Test
    public void itemsCanBeAddedAndRemoved()
    {
        Room lab = new Room("lab");
        Item laptop = new Item("laptop", 3);
        lab.addItem(laptop);
        assertEquals(1, lab.getItems().size());
        lab.removeItem(laptop);
        assertTrue(lab.getItems().isEmpty());
    }

    @Test
    public void totalWeightAddsUp()
    {
        Room lab = new Room("lab");
        lab.addItem(new Item("laptop", 3));
        lab.addItem(new Item("keyboard", 1));
        assertEquals(4, lab.getTotalWeight());
    }

    @Test
    public void findItemByName()
    {
        Room lab = new Room("lab");
        Item laptop = new Item("laptop", 3);
        lab.addItem(laptop);
        assertSame(laptop, lab.findItem("laptop"));
        assertNull(lab.findItem("mug"));
    }
}