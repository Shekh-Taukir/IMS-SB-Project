package com.tsTech.practice.IMS_v2.patient.service.impl;

import com.tsTech.practice.IMS_v2.common.entity.enums.UserPrefixEnum;
import com.tsTech.practice.IMS_v2.common.entity.enums.UserSexEnum;
import com.tsTech.practice.IMS_v2.common.entity.enums.UserSexualOrientation;
import com.tsTech.practice.IMS_v2.common.exception.BusinessValidationException;
import com.tsTech.practice.IMS_v2.common.exception.ResourceNotFoundException;
import com.tsTech.practice.IMS_v2.common.mapper.baseMapper.BaseRecordMapperImpl;
import com.tsTech.practice.IMS_v2.office.entities.Office;
import com.tsTech.practice.IMS_v2.office.entities.Provider;
import com.tsTech.practice.IMS_v2.office.repository.OfficeRepository;
import com.tsTech.practice.IMS_v2.office.repository.ProviderRepository;
import com.tsTech.practice.IMS_v2.patient.dto.projectionInterface.PatientProjection;
import com.tsTech.practice.IMS_v2.patient.dto.records.request.PatientRequest;
import com.tsTech.practice.IMS_v2.patient.dto.records.response.PatientResponse;
import com.tsTech.practice.IMS_v2.patient.entities.Patient;
import com.tsTech.practice.IMS_v2.patient.mapper.PatientMapper;
import com.tsTech.practice.IMS_v2.patient.mapper.PatientMapperImpl;
import com.tsTech.practice.IMS_v2.patient.repository.PatientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestTemplate;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.projection.ProjectionFactory;
import org.springframework.data.projection.SpelAwareProxyProjectionFactory;
import org.springframework.security.core.parameters.P;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatientServiceImplTest {

    @Mock
    PatientRepository patientRepository;

    @Mock
    OfficeRepository officeRepository;

    @Mock
    ProviderRepository providerRepository;

    @Spy
    PatientMapper mapper = new PatientMapperImpl(new BaseRecordMapperImpl());

    @InjectMocks
    PatientServiceImpl patientService;

    private final ProjectionFactory projectionFactory = new SpelAwareProxyProjectionFactory();

    private Patient patient;
    private Office office;
    private Provider provider;

    @BeforeEach
    void setup() {
        office = Office.builder()
                       .officeName("Test Office")
                       .officeCode("TSTOFF")
                       .phoneNo("123456789")
                       .email("testOffice@gmail.com")
                       .faxNo("123456789")
                       .address1("Street 1")
                       .zipCode("380055")
                       .build();

        office.setCreatedAt(LocalDateTime.now());
        office.setUpdatedAt(LocalDateTime.now());
        office.setTranId(2L);
        office.setCreatedBy(-1L);

        provider = Provider.builder()
                           .firstName("Prov1")
                           .lastName("Prov1")
                           .prefix(UserPrefixEnum.dr)
                           .designation("Dr")
                           .address1("Street 21")
                           .email("prov1@gmail.com")
                           .birthDate(LocalDate.now().minusYears(25))
                           .office(office)
                           .build();

        provider.setCreatedAt(LocalDateTime.now());
        provider.setUpdatedAt(LocalDateTime.now());
        provider.setTranId(2L);
        provider.setCreatedBy(-1L);

        patient = Patient.builder()
                         .firstName("pat1")
                         .lastName("pat1")
                         .middleName("mid1")
                         .aka("aka1")
                         .address1("Street 51")
                         .email("pat1@gmail.com")
                         .prefix(UserPrefixEnum.mr)
                         .birthDate(LocalDate.now().minusYears(20))
                         .sexualOrientation(UserSexualOrientation.hetroSex)
                         .sex(UserSexEnum.male)
                         .office(office)
                         .provider(provider)
                         .build();

        patient.setCreatedAt(LocalDateTime.now());
        patient.setUpdatedAt(LocalDateTime.now());
        patient.setTranId(1L);
        patient.setCreatedBy(-1L);
    }

    @Test
    void testGetAllPatients_WhenPatientIsAbsent_ThenReturnEmptyList() {
        //assign

        //stubbing
        when(patientRepository.findAllWithOfficeAndProvider()).thenReturn(List.of());

        //act
        List<PatientResponse> patientResponses = patientService.getAllPatients();

        //assert
        assertThat(patientResponses)
                .isNotNull()
                .isEmpty();

        verify(patientRepository, times(1)).findAllWithOfficeAndProvider();
        verifyNoMoreInteractions(patientRepository);
    }

    @Test
    void testGetAllPatients_WhenTwoPatientsArePresent_ThenReturnPatientResponseList() {
        //assign
        PatientProjection pat1 = getPatientProjection(1L, "Pat1", "Pat1", "pat1@gmail.com");
        PatientProjection pat2 = getPatientProjection(2L, "Pat2", "Pat2", "pat2@gmail.com");

        //stubbing
        when(patientRepository.findAllWithOfficeAndProvider()).thenReturn(List.of(pat1, pat2));

        //act

        List<PatientResponse> patientResponses = patientService.getAllPatients();

        //assert
        assertThat(patientResponses)
                .isNotNull()
                .isNotEmpty()
                .hasSize(2);

        assertThat(patientResponses)
                .extracting(PatientResponse::email)
                .containsExactly(pat1.getEmail(), pat2.getEmail());

        assertThat(patientResponses)
                .extracting(PatientResponse::firstName)
                .containsExactly(pat1.getFirstName(), pat2.getFirstName());

        assertThat(patientResponses)
                .extracting(PatientResponse::lastName)
                .containsExactly(pat1.getLastName(), pat2.getLastName());

        verify(patientRepository, times(1)).findAllWithOfficeAndProvider();
        verifyNoMoreInteractions(patientRepository);
    }

    @Test
    void testGetPatientById_WhenPatientIsAbsent_ThenThrowResourceNotFoundException() {
        //assign
        Long id = 199L;

        //stubbing
        when(patientRepository.getPatientWithOfficeAndProviderEntityById(id))
                .thenThrow(new ResourceNotFoundException("Patient", id));

        //act abd assert
        assertThatThrownBy(() -> patientService.getPatientById(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Patient not found for id : " + id);

        //assert
        verify(patientRepository, times(1)).getPatientWithOfficeAndProviderEntityById(id);
        verifyNoMoreInteractions(patientRepository);
    }

    @Test
    void testGetPatientById_WhenPatientIsPresent_ThenReturnPatientResponse() {
        //assign
        Long id = 1L;
        PatientProjection patProj1 = getPatientProjection(id, "pat1", "pat1", "pat1@gmail.com");

        //stubbing
        when(patientRepository.getPatientWithOfficeAndProviderEntityById(id)).thenReturn(patProj1);

        //act
        PatientResponse response = patientService.getPatientById(id);

        //assert
        assertThat(response)
                .isNotNull()
                .satisfies(res -> {
                    assertThat(response.email()).isEqualTo(patProj1.getEmail());
                    assertThat(response.firstName()).isEqualTo(patProj1.getFirstName());
                    assertThat(response.lastName()).isEqualTo(patProj1.getLastName());
                });

        verify(patientRepository, times(1)).getPatientWithOfficeAndProviderEntityById(id);
        verifyNoMoreInteractions(patientRepository);
    }

    @Test
    void testAddPatient_WhenPatientRequestHasInvalidOfficeId_ThenThrowResourceNotFoundException() {
        //assign
        Long invalidOfficeId = 1L;
        Long providerId = provider.getTranId();
        PatientRequest patientRequest = getPatientRequest(invalidOfficeId, providerId, false);

        //stubbing
        when(officeRepository.getEntityById(invalidOfficeId))
                .thenThrow(
                        new ResourceNotFoundException("Office", invalidOfficeId)
                );
//        when(providerRepository.getEntityByIdAndOffice(providerId, officeId)).thenReturn(provider);

        //act
        assertThatThrownBy(() -> patientService.addPatient(patientRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Office not found for id : " + invalidOfficeId);

        //assert
        verify(patientRepository, never()).save(any());
        verify(officeRepository, times(1)).getEntityById(invalidOfficeId);

        verifyNoMoreInteractions(officeRepository);
        verifyNoInteractions(providerRepository, patientRepository);
    }

    @Test
    void testAddPatient_WhenPatientRequestHasInvalidProviderId_ThenThrowResourceNotFoundException() {
        //assign
        Long officeId = office.getTranId();
        Long providerId = 1L;
        PatientRequest patientRequest = getPatientRequest(officeId, providerId, false);

        //stubbing
        when(officeRepository.getEntityById(officeId)).thenReturn(office);
        when(providerRepository.getEntityByIdAndOffice(providerId, officeId))
                .thenThrow(
                        new ResourceNotFoundException("Provider", providerId)
                );

        //act
        assertThatThrownBy(() -> patientService.addPatient(patientRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Provider not found for id : " + providerId);

        //assert
        verify(patientRepository, never()).save(patient);
        verifyNoMoreInteractions(patientRepository);
    }

    @Test
    void testAddPatient_WhenPatientRequestHasMismatchedOfficeAndProvider_ThenThrowBusinessValidationException() {
        //assign
        Long officeId = office.getTranId();
        Long providerId = 1L;
        PatientRequest patientRequest = getPatientRequest(officeId, providerId, false);

        //stubbing
        when(officeRepository.getEntityById(officeId)).thenReturn(office);
        when(providerRepository.getEntityByIdAndOffice(providerId, officeId))
                .thenThrow(
                        new BusinessValidationException("Current provider does not belongs to the new office. Please provide a valid provider for that office.", "PROVIDER_OFFICE_MISMATCH")
                );

        //act
        assertThatThrownBy(() -> patientService.addPatient(patientRequest))
                .isInstanceOf(BusinessValidationException.class)
                .satisfies(ex -> {
                    BusinessValidationException bve = (BusinessValidationException) ex;

                    assertThat(bve.getMessage()).isEqualTo("Current provider does not belongs to the new office. Please provide a valid provider for that office.");
                    assertThat(bve.getErrorCode()).isEqualTo("PROVIDER_OFFICE_MISMATCH");
                });

        //assert
        verify(patientRepository, never()).save(any());
        verify(officeRepository, times(1)).getEntityById(officeId);
        verify(providerRepository, times(1)).getEntityByIdAndOffice(providerId, officeId);

        verifyNoMoreInteractions(officeRepository, providerRepository);
        verifyNoInteractions(patientRepository);
    }

    @Test
    void testAddPatient_WhenPatientRequestIsValid_ThenReturnPatientResponse() {
        //assign
        Long officeId = office.getTranId();
        Long providerId = provider.getTranId();
        PatientRequest patientRequest = getPatientRequest(officeId, providerId, false);

        //stubbing
        when(officeRepository.getEntityById(officeId)).thenReturn(office);
        when(providerRepository.getEntityByIdAndOffice(providerId, officeId)).thenReturn(provider);
        when(patientRepository.save(any(Patient.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        //act
        PatientResponse response = patientService.addPatient(patientRequest);

        //assert
        assertThat(response)
                .isNotNull()
                .satisfies(resp -> {
                    assertThat(resp.email()).isEqualTo(patientRequest.email());
                    assertThat(resp.firstName()).isEqualTo(patientRequest.firstName());
                    assertThat(resp.lastName()).isEqualTo(patientRequest.lastName());

                    assertThat(resp.officeId()).isEqualTo(office.getTranId());
                    assertThat(resp.providerId()).isEqualTo(provider.getTranId());
                });

        verify(officeRepository, times(1)).getEntityById(officeId);
        verify(providerRepository, times(1)).getEntityByIdAndOffice(providerId, officeId);
        verify(patientRepository, times(1)).save(any(Patient.class));


        verifyNoMoreInteractions(officeRepository, providerRepository, patientRepository);
    }

    @Test
    void testUpdatePatientById_WhenPatientIsAbsent_ThenThrowResourceNotFoundException() {
        //assign
        Long patientId = 199L;
        Long officeId = office.getTranId();
        Long providerId = provider.getTranId();
        PatientRequest request = getPatientRequest(officeId, providerId, true);

        //stubbing
        when(patientRepository.getPatientEntityById(patientId))
                .thenThrow(new ResourceNotFoundException("Patient", patientId));

        //act
        assertThatThrownBy(() -> patientService.updatePatientById(patientId, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Patient not found for id : " + patientId);

        //assert
        verify(patientRepository, times(1)).getPatientEntityById(patientId);
        verifyNoInteractions(officeRepository, providerRepository);
    }

    @Test
    void testUpdatePatientById_WhenOfficeIsNotPresent_ThenThrowResourceNotFoundException() {
        //assign
        Long patientId = patient.getTranId();
        Long officeId = 199L;
        Long providerId = provider.getTranId();
        PatientRequest request = getPatientRequest(officeId, providerId, true);

        //stubbing
        when(patientRepository.getPatientEntityById(patientId)).thenReturn(patient);
        when(officeRepository.getEntityById(officeId)).thenThrow(new ResourceNotFoundException("Office", officeId));

        //act
        assertThatThrownBy(() -> patientService.updatePatientById(patientId, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Office not found for id : " + officeId);

        //assert
        verify(patientRepository, times(1)).getPatientEntityById(patientId);
        verify(officeRepository, times(1)).getEntityById(officeId);

        verify(providerRepository, never()).getEntityByIdAndOffice(providerId, officeId);
        verify(patientRepository, never()).save(any(Patient.class));

        verifyNoMoreInteractions(patientRepository, officeRepository);
        verifyNoInteractions(providerRepository);
    }

    @Test
    void testUpdatePatientById_WhenProviderIsNotPresent_ThenThrowResourceNotFoundException() {
        //assign
        Long patientId = patient.getTranId();
        Long officeId = office.getTranId();
        Long providerId = 199L;
        PatientRequest request = getPatientRequest(officeId, providerId, true);

        //stubbing
        when(patientRepository.getPatientEntityById(patientId)).thenReturn(patient);
//        when(officeRepository.getEntityById(officeId)).thenReturn(office);
        when(providerRepository.getEntityByIdAndOffice(providerId, officeId))
                .thenThrow(new ResourceNotFoundException("Provider", providerId));

        //act
        assertThatThrownBy(() -> patientService.updatePatientById(patientId, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Provider not found for id : " + providerId);

        //assert
        verify(patientRepository, times(1)).getPatientEntityById(patientId);
        verify(providerRepository, times(1)).getEntityByIdAndOffice(providerId, officeId);

        verify(patientRepository, never()).save(any(Patient.class));

        verifyNoMoreInteractions(patientRepository, officeRepository, providerRepository);
    }

    @Test
    void testUpdatePatientById_WhenProviderAndOfficeMismatch_ThenThrowBusinessValidationException() {
        //assign
        Long patientId = patient.getTranId();
        Long officeId = office.getTranId();
        Long providerId = 46L;
        PatientRequest request = getPatientRequest(officeId, providerId, true);

        //stubbing
        when(patientRepository.getPatientEntityById(patientId)).thenReturn(patient);
        when(providerRepository.getEntityByIdAndOffice(providerId, officeId))
                .thenThrow(new BusinessValidationException("Current provider does not belongs to the new office. Please provide a valid provider for that office.",
                        "PROVIDER_OFFICE_MISMATCH"));
        //act
        assertThatThrownBy(() -> patientService.updatePatientById(patientId, request))
                .isInstanceOf(BusinessValidationException.class)
                .satisfies(ex -> {
                    BusinessValidationException bve = (BusinessValidationException) ex;
                    assertThat(bve.getMessage()).isEqualTo("Current provider does not belongs to the new office. Please provide a valid provider for that office.");
                });

        //assert
        verify(patientRepository, times(1)).getPatientEntityById(patientId);
        verify(providerRepository, times(1)).getEntityByIdAndOffice(providerId, officeId);

        verify(patientRepository, never()).save(any(Patient.class));

        verifyNoMoreInteractions(patientRepository, providerRepository);
        verifyNoInteractions(officeRepository);
    }

    @Test
    void testUpdatePatientById_WhenPatientUpdateRequestIsValidWithDiffOfficeAndProvider_ThenReturnUpdatedPatientResponse() {
        //assign
        Long patientId = patient.getTranId();
        Office newOffice = copyOfficeDetails(office, "New Office", 3L);
        Provider newProvider = copyProviderDetails(provider, newOffice, "new DOc", 3L);

        Long officeId = newOffice.getTranId();
        Long providerId = newProvider.getTranId();

        PatientRequest request = getPatientRequest(officeId, providerId, true);

        //stubbing
        when(patientRepository.getPatientEntityById(patientId)).thenReturn(patient);
        when(officeRepository.getEntityById(officeId)).thenReturn(newOffice);
        when(providerRepository.getEntityByIdAndOffice(providerId, officeId)).thenReturn(newProvider);

        when(patientRepository.save(any(Patient.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        //act
        PatientResponse response = patientService.updatePatientById(patientId, request);

        //assert
        assertThat(response).isNotNull();
        assertThat(response)
                .satisfies(resp -> {
                    assertThat(resp.email()).isEqualTo(request.email());
                    assertThat(resp.firstName()).isEqualTo(request.firstName());
                    assertThat(resp.lastName()).isEqualTo(request.lastName());

                    assertThat(resp.officeId()).isEqualTo(request.officeId());
                    assertThat(resp.providerId()).isEqualTo(request.providerId());
                });
        verify(patientRepository, times(1)).save(any(Patient.class));
        verify(officeRepository, times(1)).getEntityById(officeId);
        verify(providerRepository, times(1)).getEntityByIdAndOffice(providerId, officeId);
        verify(patientRepository, times(1)).getPatientEntityById(patientId);

        verifyNoMoreInteractions(patientRepository, officeRepository, providerRepository);
    }

    @Test
    void testUpdatePatientById_WhenPatientUpdateRequestIsValidWithOfficeAndProviderSame_ThenReturnUpdatedPatientResponse() {
        //assign
        Long patientId = patient.getTranId();

        Long officeId = office.getTranId();
        Long providerId = provider.getTranId();

        PatientRequest request = getPatientRequest(officeId, providerId, true);

        //stubbing
        when(patientRepository.getPatientEntityById(patientId)).thenReturn(patient);
        when(patientRepository.save(any(Patient.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        //act
        PatientResponse response = patientService.updatePatientById(patientId, request);

        //assert
        assertThat(response).isNotNull();
        assertThat(response)
                .satisfies(resp -> {
                    assertThat(resp.email()).isEqualTo(request.email());
                    assertThat(resp.firstName()).isEqualTo(request.firstName());
                    assertThat(resp.lastName()).isEqualTo(request.lastName());

                    assertThat(resp.officeId()).isEqualTo(request.officeId());
                    assertThat(resp.providerId()).isEqualTo(request.providerId());
                });
        verify(patientRepository, times(1)).save(any(Patient.class));
        verify(patientRepository, times(1)).getPatientEntityById(patientId);

        verifyNoMoreInteractions(patientRepository);
        verifyNoInteractions(officeRepository, providerRepository);
    }

    @Test
    void testDeleteById_WhenPatientIsAbsent_ThenThrowResourceNotFoundException() {
        //assign
        Long patientId = 199L;

        //stubbing
        when(patientRepository.getPatientEntityById(patientId))
                .thenThrow(new ResourceNotFoundException("Patient", patientId));

        //act
        assertThatThrownBy(() -> patientService.deletePatientById(patientId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Patient not found for id : " + patientId);

        //assert
        verify(patientRepository, times(1)).getPatientEntityById(patientId);
        verify(patientRepository, never()).delete(any(Patient.class));
        verifyNoMoreInteractions(patientRepository);
    }

    @Test
    void testDeleteById_WhenPatientIsPresent_ThenDeletePatient() {
        //assign
        Long patientId = 1L;

        //stubbing
        when(patientRepository.getPatientEntityById(patientId)).thenReturn(patient);

        //act
        patientService.deletePatientById(patientId);

        //assert
        verify(patientRepository, times(1)).getPatientEntityById(patientId);
        verify(patientRepository, times(1)).delete(any(Patient.class));
        verifyNoMoreInteractions(patientRepository);
        verifyNoInteractions(providerRepository, officeRepository);
    }

    @Test
    void testPatchPatientById_WhenPatientIsAbsent_ThenThrowResourceNotFoundException() {
        //assign
        Long patientId = 1L;
        Map<String, Object> patchData = Map.of("lastName", "Updated one");

        //stubbing
        when(patientRepository.getPatientEntityById(patientId)).thenThrow(new ResourceNotFoundException("Patient", patientId));

        //act
        assertThatThrownBy(() -> patientService.patchPatientById(patientId, patchData))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Patient not found for id : " + patientId);

        //assert
        verify(patientRepository, times(1)).getPatientEntityById(patientId);
        verify(patientRepository, never()).save(any(Patient.class));

        verifyNoMoreInteractions(patientRepository);
        verifyNoInteractions(providerRepository, officeRepository);
    }

    @Test
    void testPatchPatientById_WhenPatientIsPresentButOfficeIsAbsent_ThenThrowResourceNotFoundException() {
        //assign
        Long patientId = patient.getTranId();
        Long newOfficeId = 3L;
        Long providerId = provider.getTranId();
        Map<String, Object> patchData = Map.of("lastName", "Updated one", "officeId", newOfficeId);
//        Office newOffice = copyOfficeDetails(office, "officeOne", 3L);

        //stubbing
        when(patientRepository.getPatientEntityById(patientId)).thenReturn(patient);
        when(providerRepository.checkProviderFallsUnderOffice(providerId, newOfficeId)).thenReturn(true);
        when(officeRepository.getEntityById(newOfficeId))
                .thenThrow(new ResourceNotFoundException("Office", newOfficeId));

        //act
        assertThatThrownBy(() -> patientService.patchPatientById(patientId, patchData))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Office not found for id : " + newOfficeId);

        //assert
        verify(patientRepository, times(1)).getPatientEntityById(patientId);
        verify(providerRepository, times(1)).checkProviderFallsUnderOffice(providerId, newOfficeId);
        verifyNoMoreInteractions(patientRepository, officeRepository);
    }

    @Test
    void testPatchPatientById_WhenPatientIsPresentButProviderIsAbsent_ThenThrowResourceNotFoundException() {
        //assign
        Long patientId = patient.getTranId();
        Long officeId = office.getTranId();
        Long newProviderId = 3L;
        Map<String, Object> patchData = Map.of("lastName", "Updated one", "providerId", newProviderId);

        //stubbing
        when(patientRepository.getPatientEntityById(patientId)).thenReturn(patient);
        when(providerRepository.getEntityByIdAndOffice(newProviderId, officeId))
                .thenThrow(
                        new ResourceNotFoundException("Provider", newProviderId)
                );

        //act
        assertThatThrownBy(() -> patientService.patchPatientById(patientId, patchData))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Provider not found for id : " + newProviderId);

        //assert
        verify(patientRepository, times(1)).getPatientEntityById(patientId);
        verify(providerRepository, times(1)).getEntityByIdAndOffice(newProviderId, officeId);
        verify(patientRepository, never()).save(any(Patient.class));

        verifyNoMoreInteractions(patientRepository, providerRepository);
        verifyNoMoreInteractions(officeRepository);
    }

    @Test
    void testPatchPatientById_WhenPatientIsPresentWithNewValidProvider_ThenUpdatePatientAndReturnPatientResponse() {
        //assign
        Long patientId = patient.getTranId();
        Long officeId = office.getTranId();
        Long newProviderId = 3L;
        Provider newProvider = copyProviderDetails(provider, office, "New Provider", newProviderId);
        Map<String, Object> patchData = Map.of("providerId", newProviderId);

        //stubbing
        when(patientRepository.getPatientEntityById(patientId)).thenReturn(patient);
        when(providerRepository.getEntityByIdAndOffice(newProviderId, officeId)).thenReturn(newProvider);
        when(patientRepository.save(any(Patient.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        System.out.println("current provider: " + patient.getProvider().getTranId());

        //act
        PatientResponse response = patientService.patchPatientById(patientId, patchData);

        //assert
        assertThat(response)
                .isNotNull()
                .satisfies(resp -> {
                    assertThat(resp.providerId()).isEqualTo(newProviderId);
                });
        verify(patientRepository, times(1)).save(any(Patient.class));
        verify(patientRepository, times(1)).getPatientEntityById(patientId);
        verify(providerRepository, times(1)).getEntityByIdAndOffice(newProviderId, officeId);
        verifyNoMoreInteractions(patientRepository, officeRepository, providerRepository);
    }

    @Test
    void testPatchPatientById_WhenPatientIsPresentWithNewValidOfficeAndData_ThenUpdatePatientAndReturnPatientResponse() {
        //assign
        Long patientId = patient.getTranId();
        Long newOfficeId = 3L;

        Office newOffice = copyOfficeDetails(office, "newOffice", newOfficeId);
        Long providerId = provider.getTranId();
        Map<String, Object> patchData = Map.of("lastName", "Updated one", "prefix", "dr", "officeId", newOfficeId);

        //stubbing
        when(patientRepository.getPatientEntityById(patientId)).thenReturn(patient);
        when(providerRepository.checkProviderFallsUnderOffice(providerId, newOfficeId)).thenReturn(true);
        when(officeRepository.getEntityById(newOfficeId)).thenReturn(newOffice);
        when(patientRepository.save(any(Patient.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        //act
        PatientResponse response = patientService.patchPatientById(patientId, patchData);

        //assert
        assertThat(response)
                .isNotNull()
                .satisfies(resp -> {
                    assertThat(resp.officeId()).isEqualTo(newOfficeId);
                    assertThat(resp.lastName()).isEqualTo(patchData.get("lastName"));
                    assertThat(resp.prefix().name()).isEqualTo(patchData.get("prefix"));
                });


        verify(patientRepository, times(1)).save(any(Patient.class));
        verify(patientRepository, times(1)).getPatientEntityById(patientId);
        verify(providerRepository, times(1)).checkProviderFallsUnderOffice(providerId, newOfficeId);
        verifyNoMoreInteractions(patientRepository, officeRepository, providerRepository);
    }

    //internal methods
    private PatientProjection getPatientProjection(Long id, String firstName, String lastName, String email) {
        Map<String, Object> data = new HashMap<>();
        data.put("tranId", id);
        data.put("firstName", firstName);
        data.put("lastName", lastName);
        data.put("middleName", "M");
        data.put("aka", "JD");
        data.put("address1", "Street 51");
        data.put("address2", "Apt 4B");
        data.put("birthDate", LocalDate.now().minusYears(25));
        data.put("deceasedDate", null);
        data.put("email", email);
        data.put("prefix", UserPrefixEnum.mr);
        data.put("sex", UserSexEnum.male);
        data.put("note", "Regular checkup");
        data.put("sexualOrientation", UserSexualOrientation.hetroSex);
        data.put("officeName", office.getOfficeName());
        data.put("providerName", provider.getPrefix() + " " + provider.getLastName());
        data.put("officeId", 1L);
        data.put("providerId", 1L);

        return projectionFactory.createProjection(PatientProjection.class, data);
    }

    private PatientRequest getPatientRequest(Long officeId, Long providerId, boolean isForUpdate) {
        String firstName = patient.getFirstName();

        if (isForUpdate)
            firstName = "Updated name";

        return new PatientRequest(
                firstName,
                patient.getLastName(),
                patient.getMiddleName(),
                patient.getAka(),
                patient.getAddress1(),
                patient.getAddress2(),
                patient.getBirthDate(),
                patient.getDeceasedDate(),
                patient.getEmail(),
                patient.getPrefix(),
                patient.getSex(),
                patient.getNote(),
                patient.getSexualOrientation(),
                officeId,
                providerId
        );
    }

    private Office copyOfficeDetails(Office source, String name, Long tranId) {
        Office newOffice = Office.builder()
                                 .officeName(name)
                                 .officeCode(source.getOfficeCode())
                                 .phoneNo(source.getPhoneNo())
                                 .email(source.getEmail())
                                 .faxNo(source.getFaxNo())
                                 .address1(source.getAddress1())
                                 .zipCode(source.getZipCode())
                                 .build();

        newOffice.setCreatedAt(LocalDateTime.now());
        newOffice.setUpdatedAt(LocalDateTime.now());
        newOffice.setTranId(tranId);
        newOffice.setCreatedBy(-1L);

        return newOffice;
    }

    private Provider copyProviderDetails(Provider source, Office office, String firstName, Long tranId) {
        Provider newProvider = Provider.builder()
                                       .firstName(firstName)
                                       .lastName(source.getLastName())
                                       .designation(source.getDesignation())
                                       .address1(source.getAddress1())
                                       .email(source.getEmail())
                                       .prefix(UserPrefixEnum.dr)
                                       .birthDate(LocalDate.now().minusYears(25))
                                       .office(office)
                                       .build();

        newProvider.setCreatedAt(LocalDateTime.now());
        newProvider.setUpdatedAt(LocalDateTime.now());
        newProvider.setTranId(tranId);
        newProvider.setCreatedBy(-1L);

        return newProvider;
    }
}