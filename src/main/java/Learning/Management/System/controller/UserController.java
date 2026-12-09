package Learning.Management.System.controller;


import Learning.Management.System.dto.UserRegistrationDTO;
import Learning.Management.System.dto.UserResponseDTO;
import Learning.Management.System.dto.LearnerOptionDTO;
import Learning.Management.System.entity.User;
import Learning.Management.System.service.ExcelExporterService;
import Learning.Management.System.service.UserService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private final UserService userService;

    @GetMapping
    public Page<UserResponseDTO> getAllUsers(@PageableDefault Pageable pageable) {
        return userService.getAllUsers(pageable);
    }

    @GetMapping("/learners")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Page<LearnerOptionDTO> getLearners(@PageableDefault(size = 100) Pageable pageable) {
        return userService.getLearners(pageable);
    }

    @PostMapping
    public ResponseEntity<UserResponseDTO> registerUser(@Valid @RequestBody UserRegistrationDTO dto) {
        return ResponseEntity.ok(userService.registerUser(dto));
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> registerUserLegacy(@Valid @RequestBody UserRegistrationDTO dto) {
        return registerUser(dto);
    }

    @GetMapping("export/excel")
    public void exportExcel(HttpServletResponse response) throws IOException {

        Pageable pageable = PageRequest.of(0,10);
        response.setContentType("application/octet-stream");
        DateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");
        String currentDateTime = dateFormat.format(new Date());

        String headerKey = "Content-Disposition";
        String headerValue = "attachment; filename=Learning.Excel" +  currentDateTime + ".xlsx";
        response.setHeader(headerKey, headerValue);

        Page<UserResponseDTO> users = userService.getAllUsers(pageable);

        ExcelExporterService excelExporter = new ExcelExporterService(users);

        excelExporter.export(response);
    }
}
