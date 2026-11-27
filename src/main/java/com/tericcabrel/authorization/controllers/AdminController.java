package com.tericcabrel.authorization.controllers;

import static com.tericcabrel.authorization.utils.Constants.FORBIDDEN_MESSAGE;
import static com.tericcabrel.authorization.utils.Constants.INVALID_DATA_MESSAGE;
import static com.tericcabrel.authorization.utils.Constants.ROLE_ADMIN;
import static com.tericcabrel.authorization.utils.Constants.SWG_ADMIN_CREATE_ERROR;
import static com.tericcabrel.authorization.utils.Constants.SWG_ADMIN_CREATE_MESSAGE;
import static com.tericcabrel.authorization.utils.Constants.SWG_ADMIN_CREATE_OPERATION;
import static com.tericcabrel.authorization.utils.Constants.SWG_ADMIN_DELETE_MESSAGE;
import static com.tericcabrel.authorization.utils.Constants.SWG_ADMIN_DELETE_OPERATION;
import static com.tericcabrel.authorization.utils.Constants.SWG_ADMIN_TAG_DESCRIPTION;
import static com.tericcabrel.authorization.utils.Constants.SWG_ADMIN_TAG_NAME;
import static com.tericcabrel.authorization.utils.Constants.UNAUTHORIZED_MESSAGE;

import com.tericcabrel.authorization.exceptions.ResourceNotFoundException;
import com.tericcabrel.authorization.models.dtos.CreateUserDto;
import com.tericcabrel.authorization.models.entities.Role;
import com.tericcabrel.authorization.models.entities.User;
import com.tericcabrel.authorization.models.response.BadRequestResponse;
import com.tericcabrel.authorization.models.response.InvalidDataResponse;
import com.tericcabrel.authorization.models.response.SuccessResponse;
import com.tericcabrel.authorization.models.response.UserResponse;
import com.tericcabrel.authorization.services.interfaces.RoleService;
import com.tericcabrel.authorization.services.interfaces.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = SWG_ADMIN_TAG_NAME, description = SWG_ADMIN_TAG_DESCRIPTION)
@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/admins")
public class AdminController {
  private final RoleService roleService;

  private final UserService userService;

  public AdminController(RoleService roleService, UserService userService) {
    this.roleService = roleService;
    this.userService = userService;
  }

  @Operation(summary = SWG_ADMIN_CREATE_OPERATION)
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = SWG_ADMIN_CREATE_MESSAGE),
      @ApiResponse(responseCode = "400", description = SWG_ADMIN_CREATE_ERROR),
      @ApiResponse(responseCode = "422", description = INVALID_DATA_MESSAGE),
  })
  @PreAuthorize("hasRole('ROLE_SUPER_ADMIN')")
  @PostMapping(value = "")
  public ResponseEntity<UserResponse> create(@Valid @RequestBody CreateUserDto createUserDto)
      throws ResourceNotFoundException {
    Role roleUser = roleService.findByName(ROLE_ADMIN);

    createUserDto.setRole(roleUser)
        .setConfirmed(true)
        .setEnabled(true);

    User user = userService.save(createUserDto);

    return ResponseEntity.ok(new UserResponse(user));
  }

  @Operation(summary = SWG_ADMIN_DELETE_OPERATION)
  @ApiResponses(value = {
      @ApiResponse(responseCode = "204", description = SWG_ADMIN_DELETE_MESSAGE),
      @ApiResponse(responseCode = "401", description = UNAUTHORIZED_MESSAGE),
      @ApiResponse(responseCode = "403", description = FORBIDDEN_MESSAGE),
  })
  @PreAuthorize("hasRole('ROLE_SUPER_ADMIN')")
  @DeleteMapping(value = "/{id}")
  public ResponseEntity<Void> delete(@PathVariable String id) {
    userService.delete(id);

    return ResponseEntity.noContent().build();
  }
}