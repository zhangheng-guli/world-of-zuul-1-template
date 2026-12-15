package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CommandTest
{
    @Test
    public void knownCommandIsNotUnknown()
    {
        Command command = new Command("go", "east");
        assertFalse(command.isUnknown());
        assertTrue(command.hasSecondWord());
    }

    @Test
    public void nullFirstWordMeansUnknown()
    {
        Command command = new Command(null, "east");
        assertTrue(command.isUnknown());
        assertNull(command.getCommandWord());
    }

    @Test
    public void commandWithoutSecondWord()
    {
        Command command = new Command("help", null);
        assertFalse(command.hasSecondWord());
        assertNull(command.getSecondWord());
    }
}