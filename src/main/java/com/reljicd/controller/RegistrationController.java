
package com.reljicd.controller;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

import com.reljicd.dto.RegistrationDto;
import com.reljicd.model.User;
import com.reljicd.service.UserService;

@Controller
public class RegistrationController {

    private final UserService userService;

    @Autowired
    public RegistrationController(UserService userService) {
        this.userService = userService;
    }

    @RequestMapping(value = "/registration", method = RequestMethod.GET)
    public ModelAndView registration() {
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.addObject("user", new RegistrationDto());
        modelAndView.setViewName("/registration");
        return modelAndView;
    }

    @RequestMapping(value = "/registration", method = RequestMethod.POST)
    public ModelAndView createNewUser(
            @Valid RegistrationDto registrationDto,
            BindingResult bindingResult) {

        if (userService.findByEmail(registrationDto.getEmail()).isPresent()) {
            bindingResult.rejectValue(
                    "email",
                    "error.user",
                    "There is already a user registered with the email provided"
            );
        }

        if (userService.findByUsername(registrationDto.getUsername()).isPresent()) {
            bindingResult.rejectValue(
                    "username",
                    "error.user",
                    "There is already a user registered with the username provided"
            );
        }

        ModelAndView modelAndView = new ModelAndView();

        if (bindingResult.hasErrors()) {
            modelAndView.addObject("user", registrationDto);
            modelAndView.setViewName("/registration");
        } else {
            User user = new User();
            user.setEmail(registrationDto.getEmail());
            user.setPassword(registrationDto.getPassword());
            user.setUsername(registrationDto.getUsername());
            user.setName(registrationDto.getName());
            user.setLastName(registrationDto.getLastName());

            userService.saveUser(user);

            modelAndView.addObject("successMessage",
                    "User has been registered successfully");
            modelAndView.addObject("user", new RegistrationDto());
            modelAndView.setViewName("/registration");
        }

        return modelAndView;
    }
}
