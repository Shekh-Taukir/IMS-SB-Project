package com.tsTech.practice.IMS_v2.patient.repository;

import com.tsTech.practice.IMS_v2.TestContainerConfiguration;
import com.tsTech.practice.IMS_v2.common.entity.enums.UserPrefixEnum;
import com.tsTech.practice.IMS_v2.common.entity.enums.UserSexEnum;
import com.tsTech.practice.IMS_v2.common.entity.enums.UserSexualOrientation;
import com.tsTech.practice.IMS_v2.common.exception.ResourceNotFoundException;
import com.tsTech.practice.IMS_v2.office.entities.Office;
import com.tsTech.practice.IMS_v2.office.entities.Provider;
import com.tsTech.practice.IMS_v2.office.repository.OfficeRepository;
import com.tsTech.practice.IMS_v2.office.repository.ProviderRepository;
import com.tsTech.practice.IMS_v2.patient.dto.projectionInterface.PatientProjection;
import com.tsTech.practice.IMS_v2.patient.entities.Patient;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest(showSql = false)

//this imports the config file, to setup the Postgres test container for testing
@Import(TestContainerConfiguration.class)

//by default @DataJpaTest sets up the h2 db to run the tests, but we have done the setup for Postgres test container, so this default h2 db is not needed
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class PatientRepositoryTest {

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private OfficeRepository officeRepository;

    @Autowired
    private ProviderRepository providerRepository;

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
        office.setCreatedBy(-1L);

        officeRepository.save(office);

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
        provider.setCreatedBy(-1L);

        providerRepository.save(provider);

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
        patient.setCreatedBy(-1L);
    }

    @Test
    void testGetPatientEntityById_WhenPatientIsPresent_ThenReturnPatientObject() {
        //assign
        Patient savedPatient = persistDefaultPatient();
        Long id = savedPatient.getTranId();

        //act
        Patient testPatient = patientRepository.getPatientEntityById(id);

        //assert
        assertThat(testPatient).isNotNull();
        assertThat(testPatient.getEmail()).isEqualTo(savedPatient.getEmail());
        assertThat(testPatient.getProvider()).isEqualTo(provider);
        assertThat(testPatient.getOffice()).isEqualTo(office);
    }

    @Test
    void testGetPatientEntityById_WhenPatientIsAbsent_ThenThrowResourceNotFoundException() {
        //assign
        Long id = 100L;

        //act and assert
        assertThatThrownBy(() -> patientRepository.getPatientEntityById(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Patient not found for id : " + id);
    }

    @Test
    void testFindAllWithOfficeAndProvider_WhenPatientListIsEmpty_ThenReturnEmptyList() {
        //assign

        //act
        List<PatientProjection> patientProjections = patientRepository.findAllWithOfficeAndProvider();

        //assert
        assertThat(patientProjections)
                .isNotNull()
                .isEmpty();
    }

    @Test
    void testFindAllWithOfficeAndProvider_WhenPatientArePresent_ThenReturnPatientList() {
        //assign
        Patient savedPatient = persistDefaultPatient();
        Patient savedPatient2 = persistNewPatient("pat2", "pat2", "pat2@gmail.com");

        //act
        List<PatientProjection> patientProjections = patientRepository.findAllWithOfficeAndProvider();

        //assert
        assertThat(patientProjections)
                .isNotNull()
                .isNotEmpty()
                .hasSize(2);

        assertThat(patientProjections)
                .allSatisfy(proj -> {
//                    System.out.println("called for checking office and provider");
                    assertThat(proj.getOfficeId()).isEqualTo(office.getTranId());
                    assertThat(proj.getProviderId()).isEqualTo(provider.getTranId());
                });

        assertThat(patientProjections)
                .extracting(PatientProjection::getEmail)
                .containsExactly(savedPatient2.getEmail(), savedPatient.getEmail());
    }

    @Test
    void testFindByIdWithOfficeAndProvider_WhenPatientIsAbsent_ThenReturnOptionalEmpty() {
        //assign
        Long id = 199L;

        //act
        Optional<PatientProjection> optionalPat = patientRepository.findByIdWithOfficeAndProvider(id);

        //assert
        assertThat(optionalPat).isNotNull().isEmpty();
    }

    @Test
    void testFindByIdWithOfficeAndProvider_WhenPatientIsPresent_thenReturnPatientProjection() {
        //assign
        Patient savedPat = persistDefaultPatient();
        Long id = savedPat.getTranId();

        //act
        Optional<PatientProjection> optionalProj = patientRepository.findByIdWithOfficeAndProvider(id);

        //assert
        /*assertThat(optionalProj).isNotNull().isNotEmpty();
        assertThat(optionalProj).isPresent();
        assertThat(optionalProj.get().getEmail()).isEqualTo(savedPat.getEmail());
        assertThat(optionalProj.get().getOfficeId()).isEqualTo(office.getTranId());
        assertThat(optionalProj.get().getProviderId()).isEqualTo(provider.getTranId());*/

        assertThat(optionalProj)
                .isNotNull()
                .isNotEmpty()
                .isPresent()
                .hasValueSatisfying(proj -> {
                    assertThat(proj.getEmail()).isEqualTo(savedPat.getEmail());
                    assertThat(proj.getOfficeId()).isEqualTo(office.getTranId());
                    assertThat(proj.getProviderId()).isEqualTo(provider.getTranId());
                });
    }

    @Test
    void testGetPatientWithOfficeAndProviderEntityById_WhenPatientIsAbsent_ThenThrowResourceNotFoundException() {
        //assign
        Long id = 199L;

        //act and assert
        assertThatThrownBy(() -> patientRepository.getPatientWithOfficeAndProviderEntityById(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Patient not found for id : " + id);
    }

    @Test
    void testGetPatientWithOfficeAndProviderEntityById_WhenPatientIsPresent_ThenReturnPatientProjection() {
        //assign
        Patient savedPat = persistDefaultPatient();
        Long id = savedPat.getTranId();

        //act
        PatientProjection patProj = patientRepository.getPatientWithOfficeAndProviderEntityById(id);

        //assert
        assertThat(patProj)
                .isNotNull()
                .satisfies(proj -> {
                    assertThat(proj.getEmail()).isEqualTo(savedPat.getEmail());
                    assertThat(proj.getOfficeId()).isEqualTo(office.getTranId());
                    assertThat(proj.getProviderId()).isEqualTo(provider.getTranId());

                });
    }

    @Test
    void testPatientExistsById_WhenPatientIsAbsent_ThenThrowResourceNotFoundException() {
        //assign
        Long id = 199L;

        //act and assert
        assertThatThrownBy(() -> patientRepository.patientExistsById(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Patient not found for id : " + id);
    }

    @Test
    void testPatientExistsById_WhenPatientIsPresent_ThenReturnVoid() {
        //assign
        Patient savedPatient = persistDefaultPatient();
        Long id = savedPatient.getTranId();

        //act and assert
        assertThatCode(() -> patientRepository.patientExistsById(id))
                .doesNotThrowAnyException();
    }


    //Internal Methods
    private Patient persistDefaultPatient() {
        return patientRepository.saveAndFlush(patient);
    }

    //create a new patient based on name, and email passed, and return the saved patient
    private Patient persistNewPatient(String firstName, String lastName, String email) {
        Patient p = Patient.builder()
                           .firstName(firstName)
                           .lastName(lastName)
                           .middleName("mid2")
                           .aka("aka2")
                           .address1("Street 51")
                           .email(email)
                           .prefix(UserPrefixEnum.mr)
                           .birthDate(LocalDate.now().minusYears(21))
                           .sexualOrientation(UserSexualOrientation.hetroSex)
                           .sex(UserSexEnum.male)
                           .office(office)
                           .provider(provider)
                           .build();

        p.setCreatedAt(LocalDateTime.now());
        p.setUpdatedAt(LocalDateTime.now());
        p.setCreatedBy(-1L);

        return patientRepository.save(p);
    }

}