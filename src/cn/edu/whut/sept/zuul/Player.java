package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.List;

/**
 * 玩家，记录当前位置、随身物品和负重上限。
 *
 * @author 张衡
 * @version 1.0
 */
public class Player
{
    /** 名字 */
    private String name;
    /** 现在在哪个房间 */
    private Room currentRoom;
    /** 随身物品 */
    private List<Item> items = new ArrayList<>();
    /** 负重上限 */
    private int maxWeight = 10;

    /**
     * @param name 玩家名字
     * @param startRoom 出生房间
     */
    public Player(String name, Room startRoom)
    {
        this.name = name;
        this.currentRoom = startRoom;
    }

    public String getName()
    {
        return name;
    }

    public Room getCurrentRoom()
    {
        return currentRoom;
    }

    public void setCurrentRoom(Room room)
    {
        this.currentRoom = room;
    }

    public List<Item> getItems()
    {
        return items;
    }

    public int getMaxWeight()
    {
        return maxWeight;
    }

    /**
     * @return 当前负重
     */
    public int getTotalWeight()
    {
        int total = 0;
        for(Item item : items) {
            total += item.getWeight();
        }
        return total;
    }

    /**
     * 判断还能不能扛起这件东西。
     *
     * @param item 考虑拾取的物品
     * @return 没超过上限返回 true
     */
    public boolean canCarry(Item item)
    {
        return getTotalWeight() + item.getWeight() <= maxWeight;
    }

    /**
     * 按名字在身上找物品。
     *
     * @param name 物品名
     * @return 找到的物品，没有返回 null
     */
    public Item findItem(String name)
    {
        for(Item item : items) {
            if(item.getDescription().equals(name)) {
                return item;
            }
        }
        return null;
    }
}