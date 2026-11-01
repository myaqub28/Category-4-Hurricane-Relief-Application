package com.model;

import org.junit.Test;

import java.util.UUID;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Unit test for UserList
 * @author: Dylan Patel
 * UserListTest
 */
public class UserListTest {
    
    @Test
    public void getInstanceReturn(){
        UserList userList = UserList.getInstance();
        assertTrue(userList == UserList.getInstance());
    }

    @Test 
    public void getUserUUID(){
        UserList userList = UserList.getInstance();
        userList.addUser("Williams", "BRICE", "UUID", UserType.VICTIM);
        User user = userList.getUser("UUID");
        assertEquals("UUID", userList.getUser(user.getUserId()).getUserName());
    }

    @Test 
    public void getUserNullUUID(){
        UserList userList = UserList.getInstance();
        assertTrue(userList.getUser(UUID.randomUUID()) == null);
    }

    @Test 
    public void getUserUsername(){
        UserList userList = UserList.getInstance();
        userList.addUser("James", "Copenhaver", "JCopen", UserType.VICTIM);
        assertEquals("James", userList.getUser("JCopen").getFirstName());

        
    }

    @Test 
    public void getUserUsernameNull(){
        UserList userList = UserList.getInstance();
        assertTrue(userList.getUser("NoUser")==null);

        
    }

    @Test
    public void getVolunteerUser(){
        UserList userList = UserList.getInstance();
        userList.addUser("Darla", "Moore", "DMoore", UserType.VOLUNTEER);
        assertTrue(userList.getVolunteers().contains(userList.getUser("DMoore")));
    }

    @Test
    public void getVolunteerReliefCoordinator(){
        UserList userList = UserList.getInstance();
        userList.addUser("Relief", "Coordinator", "RCoord", UserType.RELIEF_COORDINATOR);
        assertTrue(userList.getVolunteers().contains(userList.getUser("Rcoord")));
        
    }

    @Test 
    public void addValidUser(){
        UserList userList = UserList.getInstance();
        assertTrue(userList.addUser("Another", "User", "AUser", UserType.VICTIM));
    }

    @Test
    public void AddUserNull(){
        UserList userList = UserList.getInstance();
        assertFalse(userList.addUser(null, "user", "nulluser", UserType.VICTIM));
    }

    @Test
    public void AddUserDuplicate(){
        UserList userList = UserList.getInstance();
        userList.addUser("Dupe", "One", "DupeO", UserType.VICTIM);
        assertFalse(userList.addUser("Another", "Dupe", "ADupe", UserType.VICTIM));

    
    }
}
