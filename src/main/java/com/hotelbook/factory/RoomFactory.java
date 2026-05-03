package com.hotelbook.factory;

import com.hotelbook.models.Room;

public class RoomFactory {

    public static Room createRoom(int id, String name, String type) {
        double price;

        switch (type.toLowerCase()) {
            case "single":
                price = 50.0;
                break;
            case "double":
                price = 75.0;
                break;
            case "suite":
                price = 150.0;
                break;
            default:
                price = 100.0;
        }

        System.out.println("[RoomFactory] Creating " + type + " room with price: " + price);
        return new Room(id, name, type, price, true);
    }
}
