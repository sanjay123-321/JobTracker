package com.jobtracker.service;

import com.jobtracker.dto.JobApplicationRequestDTO;
import com.jobtracker.dto.JobApplicationResponseDTO;
import com.jobtracker.exception.ApplicationNotFoundException;
import com.jobtracker.exception.UnauthorizedAccessException;
import com.jobtracker.model.ApplicationStatus;
import com.jobtracker.model.JobApplication;
import com.jobtracker.model.User;
import com.jobtracker.repository.JobApplicationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JobApplicationServiceTest {

    private final JobApplicationRepository repository = mock(JobApplicationRepository.class);
    private final JobApplicationService service = new JobApplicationService(repository);

    private final User owner = user(1L);
    private final User stranger = user(2L);
    private JobApplication app;

    @BeforeEach
    void setUp() {
        app = new JobApplication();
        app.setId(5L);
        app.setCompanyName("Google");
        app.setAppliedPosition("Backend Developer");
        app.setDateApplied(LocalDate.of(2026, 1, 15));
        app.setApplicationStatus(ApplicationStatus.APPLIED);
        app.setUserDetail(owner);
        when(repository.findById(5L)).thenReturn(Optional.of(app));
        when(repository.save(any())).thenAnswer(call -> call.getArgument(0));
    }

    @Test
    void ownerCanReadTheirApplication() {
        JobApplicationResponseDTO result = service.getJobApplicationById(5L, owner);
        assertEquals("Google", result.getCompanyName());
        assertEquals(ApplicationStatus.APPLIED, result.getApplicationStatus());
    }

    @Test
    void strangerCannotRead() {
        assertThrows(UnauthorizedAccessException.class, () -> service.getJobApplicationById(5L, stranger));
    }

    @Test
    void missingApplicationIsNotFound() {
        assertThrows(ApplicationNotFoundException.class, () -> service.getJobApplicationById(404L, owner));
    }

    @Test
    void listReturnsOnlyTheUsersApplications() {
        when(repository.findByUserDetail(owner)).thenReturn(List.of(app));
        assertEquals(1, service.getAllForUser(owner).size());
        assertEquals(0, service.getAllForUser(stranger).size());
    }

    @Test
    void newApplicationBelongsToTheSignedInUser() {
        service.createJobApplication(request("Shopify", ApplicationStatus.APPLIED), stranger);
        verify(repository).save(org.mockito.ArgumentMatchers.argThat(a -> a.getUserDetail() == stranger));
    }

    @Test
    void ownerCanUpdateStatus() {
        JobApplicationResponseDTO result =
                service.updateJobApplication(5L, request("Google", ApplicationStatus.INTERVIEWING), owner);
        assertEquals(ApplicationStatus.INTERVIEWING, result.getApplicationStatus());
    }

    @Test
    void strangerCannotUpdate() {
        assertThrows(UnauthorizedAccessException.class,
                () -> service.updateJobApplication(5L, request("Hacked", ApplicationStatus.REJECTED), stranger));
        verify(repository, never()).save(any());
    }

    @Test
    void strangerCannotDelete() {
        assertThrows(UnauthorizedAccessException.class, () -> service.deleteJobApplication(5L, stranger));
        verify(repository, never()).delete(any());
    }

    private static JobApplicationRequestDTO request(String company, ApplicationStatus status) {
        JobApplicationRequestDTO dto = new JobApplicationRequestDTO();
        dto.setCompanyName(company);
        dto.setAppliedPosition("Backend Developer");
        dto.setDateApplied(LocalDate.of(2026, 1, 15));
        dto.setApplicationStatus(status);
        return dto;
    }

    private static User user(long id) {
        User user = new User();
        user.setId(id);
        return user;
    }
}
