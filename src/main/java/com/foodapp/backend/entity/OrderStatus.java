package com.foodapp.backend.entity;


public enum OrderStatus {
    PLACED,            // customer created order
    CONFIRMED,         // restaurant accepted
    PREPARING,         // kitchen preparing
    READY_FOR_PICKUP,  // packed and ready
    ASSIGNED,          // rider assigned
    PICKED_UP,         // rider collected
    OUT_FOR_DELIVERY,  // on the way
    DELIVERED,
    CANCELLED
}


//public enum OrderStatus {
//    PLACED,
//    CONFIRMED,
//    PREPARING,
//    OUT_FOR_DELIVERY,
//    DELIVERED,
//    CANCELLED
//}
