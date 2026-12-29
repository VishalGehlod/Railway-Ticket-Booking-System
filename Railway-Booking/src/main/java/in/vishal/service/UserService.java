package in.vishal.service;

import java.util.List;

import in.vishal.entity.User;

public interface UserService {
 User registerUser(User user);

 User loginUser(String email, String password);
 User getUserById(Long id);

 List<User> getAllUsers();
 
}
