package com.zentra.zentra_flow.scheduling.application;

import com.zentra.zentra_flow.identity.domain.Clinic;
import com.zentra.zentra_flow.identity.infrastructure.ClientRepository;
import com.zentra.zentra_flow.scheduling.api.dto.ProcedureRegistrationRequestDTO;
import com.zentra.zentra_flow.scheduling.api.dto.ProcedureResponseDTO;
import com.zentra.zentra_flow.scheduling.domain.Procedure;
import com.zentra.zentra_flow.scheduling.infrastructure.ProcedureRepository;
import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProcedureRegistrationServiceTest {

    @Mock
    private ProcedureRepository procedureRepository;

    @Mock
    private ClientRepository clientRepository;

    @InjectMocks
    private ProcedureRegistrationService procedureRegistrationService;

    @Test
    void registersProcedureWhenClinicExists(){
        String clinicEmail = "test@email.com";
        Clinic clinic = mock(Clinic.class);
        ProcedureRegistrationRequestDTO request = new ProcedureRegistrationRequestDTO("Ultrassonografia", "exam");

        when(clientRepository.findByEmail(clinicEmail)).thenReturn(Optional.of(clinic));
        when(procedureRepository.save(any(Procedure.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProcedureResponseDTO response = procedureRegistrationService.register(clinicEmail, request);

       assertThat(response.name()).isEqualTo("Ultrassonografia");
       assertThat(response.type()).isEqualTo("EXAM");

    }

    @Test
    void throwsExceptionWhenClinicNotFound(){
        String clinicEmail = "test@email.com";
        ProcedureRegistrationRequestDTO request = new ProcedureRegistrationRequestDTO("Tomografia Computadorizada", "exam");

        when(clientRepository.findByEmail(clinicEmail)).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class, () -> procedureRegistrationService.register(clinicEmail, request));

        verify(procedureRepository, never()).save(any(Procedure.class));

    }

    @Test
    void throwsExceptionWhenTypeIsInvalid(){
        String clinicEmail = "test@email.com";
        Clinic clinic = mock(Clinic.class);
        ProcedureRegistrationRequestDTO request = new ProcedureRegistrationRequestDTO("Consulta em ortopedia", "teste");

        when(clientRepository.findByEmail(clinicEmail)).thenReturn(Optional.of(clinic));

        assertThrows(IllegalArgumentException.class, () -> procedureRegistrationService.register(clinicEmail, request));

        verify(procedureRepository, never()).save(any(Procedure.class));

    }

}
