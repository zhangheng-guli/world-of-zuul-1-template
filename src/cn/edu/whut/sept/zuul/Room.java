package cn.edu.whut.sept.zuul;

import java.util.Set;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;

/**
 * 地图上的一个房间，存房间描述和各方向的出口。
 *
 * @author 张衡
 * @version 1.0
 */
public class Room
{
    /** 房间的描述文字 */
    private String description;
    /** 出口表，方向名对应隔壁的房间 */
    private HashMap<String, Room> exits;
    /** 房间里放的物品 */
    private List<Item> items = new ArrayList<>();

    /**
     * 建一个房间，一开始没有出口。
     *
     * @param description 房间描述
     */
    public Room(String description)
    {
        this.description = description;
        exits = new HashMap<>();
    }

    /**
     * 给某个方向加一个出口。
     *
     * @param direction 方向名，比如 east
     * @param neighbor 这个方向连着的房间
     */
    public void setExit(String direction, Room neighbor)
    {
        exits.put(direction, neighbor);
    }

    /**
     * 往房间里放一件物品。
     *
     * @param item 要放的物品
     */
    public void addItem(Item item)
    {
        items.add(item);
    }

    /**
     * 取房间里的所有物品。
     *
     * @return 物品列表，可能为空
     */
    public List<Item> getItems()
    {
        return items;
    }

    /**
     * 取房间的简短描述。
     *
     * @return 房间描述
     */
    public String getShortDescription()
    {
        return description;
    }

    /**
     * 取完整描述，房间描述后面跟上出口列表。
     *
     * @return 描述加上以 Exits: 开头的出口行
     */
    public String getLongDescription()
    {
        return "You are " + description + ".\n" + getExitString();
    }

    /**
     * 把当前房间所有出口方向拼成一个字符串。
     *
     * @return 以 Exits: 开头、方向之间用空格隔开的字符串
     */
    private String getExitString()
    {
        String returnString = "Exits:";
        Set<String> keys = exits.keySet();
        for(String exit : keys) {
            returnString += " " + exit;
        }
        return returnString;
    }

    /**
     * 取某个方向连着的房间。
     *
     * @param direction 方向名
     * @return 隔壁房间，这个方向没出口时返回 null
     */
    public Room getExit(String direction)
    {
        return exits.get(direction);
    }
}
