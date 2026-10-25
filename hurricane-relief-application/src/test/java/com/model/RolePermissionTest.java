package com.model;

public class RolePermissionTest {

    public static void main(String[] args) {
        System.out.println("Testing role permissions...");

        UserList userList = UserList.getInstance();

        userList.addUser("Rosa", "Delgado", "ROSA", UserType.VOLUNTEER);
        userList.addUser("Felix", "Johnson", "FELIX", UserType.SHELTER_MANAGER);

        User rosa = userList.getUser("ROSA");
        User felix = userList.getUser("FELIX");

        System.out.println("Rosa's role: " + rosa.getUserType());
        System.out.println("Felix's role: " + felix.getUserType());

        ReliefSystem system = new ReliefSystem();

        ReliefRequest request = new ReliefRequest(
            RequestType.TRANSPORTATION,
            Urgency.HIGH,
            true,
            rosa,
            null
        );

        request.updateStatus(RequestStatus.ASSIGNED);

        System.out.println("Initial request status: " + request.getStatus());

        // Log in as Rosa
        system.login("ROSA");

        // Rosa attempts to complete the request
        boolean result = system.completeReliefRequest(request);

        // Display the results
        System.out.println("Rosa completion attempt: " + result);
        System.out.println("Request status after Rosa's attempt: " + request.getStatus());

        // Log out Rosa
        //system.logout();

        // Log in as Felix
        system.login("FELIX");

        // Felix attempts to complete the request
        boolean felixResult = system.completeReliefRequest(request);

        // Display the results
        System.out.println("Felix completion attempt: " + felixResult);
        System.out.println("Request status after Felix's attempt: " + request.getStatus());
    } 
}
