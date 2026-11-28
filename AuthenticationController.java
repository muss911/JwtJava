package com.example.demo.controller;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.config.JwtUntil;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import org.springframework.security.core.Authentication;
//se uso controller mi da errore quando faccio register
@RestController  
@RequestMapping("/api/v1/auth")
public class AuthenticationController {
	
	private AuthenticationManager authenticationManager;
	private UserRepository userRepository;
	private PasswordEncoder encoder;
	private JwtUntil jwtUtils;
	public AuthenticationController(AuthenticationManager authenticationManager, UserRepository userRepository,
			PasswordEncoder encoder, JwtUntil jwtUtils) {
		super();
		this.authenticationManager = authenticationManager;
		this.userRepository = userRepository;
		this.encoder = encoder;
		this.jwtUtils = jwtUtils;
	}
	@PostMapping("/signin")
    public String authenticateUser(@RequestBody User user) {
        Authentication authentication = authenticationManager.authenticate(
                new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                        user.getUsername(),
                        user.getPassword()
                )
        );

        final UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return jwtUtils.generateToken(userDetails.getUsername());
    }
	@PostMapping("/signup") 
	public String registerUser(@RequestBody User user)
	{
		if(userRepository.existsByUsername(user.getUsername()))
		{
			return "User esiste gia ";
		}
		final User newUser = new User(null,user.getUsername(), encoder.encode(user.getPassword()));
		userRepository.save(newUser);
		return "utente salvato correttamente" ;
				
	}

}
