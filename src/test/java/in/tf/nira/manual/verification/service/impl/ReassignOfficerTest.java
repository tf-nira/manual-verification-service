package in.tf.nira.manual.verification.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import in.tf.nira.manual.verification.constant.CommonConstants;
import in.tf.nira.manual.verification.constant.StageCode;
import in.tf.nira.manual.verification.controller.ApplicationController;
import in.tf.nira.manual.verification.dto.ConfigResponseDTO;
import in.tf.nira.manual.verification.dto.OfficerDetailDTO;
import in.tf.nira.manual.verification.dto.OfficerReassignmentRequestDTO;
import in.tf.nira.manual.verification.dto.OfficerReassignmentResponseDTO;
import in.tf.nira.manual.verification.entity.MVSApplication;
import in.tf.nira.manual.verification.entity.MVSApplicationHistory;
import in.tf.nira.manual.verification.exception.RequestException;
import in.tf.nira.manual.verification.repository.MVSApplicationHistoryRepo;
import in.tf.nira.manual.verification.repository.MVSApplicationRepo;
import in.tf.nira.manual.verification.service.ApplicationService;
import io.mosip.kernel.core.http.RequestWrapper;
import io.mosip.kernel.core.http.ResponseWrapper;

class ReassignOfficerTest {

	private ApplicationServiceImpl service;
	private MVSApplicationRepo appRepo;
	private MVSApplicationHistoryRepo historyRepo;
	private MVSApplication app;

	@BeforeEach
	void setUp() {
		service = new ApplicationServiceImpl();
		appRepo = mock(MVSApplicationRepo.class);
		historyRepo = mock(MVSApplicationHistoryRepo.class);
		ReflectionTestUtils.setField(service, "mVSApplicationRepo", appRepo);
		ReflectionTestUtils.setField(service, "mVSApplicationHistoryRepo", historyRepo);

		// officer map as fetchUsers builds it: enabled Keycloak users only
		Map<String, List<OfficerDetailDTO>> officers = new HashMap<>();
		officers.put("MVS_OFFICER", List.of(officer("o1", "MVS_OFFICER"), officer("o2", "MVS_OFFICER")));
		officers.put("MVS_SUPERVISOR", List.of(officer("s1", "MVS_SUPERVISOR"), officer("s2", "MVS_SUPERVISOR")));
		ReflectionTestUtils.setField(service, "officerDetailMap", officers);

		app = new MVSApplication();
		app.setRegId("R1");
		app.setAssignedOfficerId("o1");
		app.setAssignedOfficerName("o1-name");
		app.setAssignedOfficerRole("MVS_OFFICER");
		app.setStage(StageCode.ASSIGNED_TO_OFFICER.getStage());
		app.setCrDTimes(LocalDateTime.now());
		when(appRepo.findById("R1")).thenReturn(Optional.of(app));
	}

	// ---------- success ----------

	@Test
	void successReassignsWithinSameRoleAndKeepsStage() {
		LocalDateTime before = LocalDateTime.now();
		OfficerReassignmentResponseDTO res = service.reassignOfficer(request("R1", "MVS_OFFICER", "o2-name"));

		assertEquals("R1", res.getRegId());
		assertEquals(CommonConstants.REASSIGNED_STATUS, res.getStatus());
		assertEquals("Application reassigned successfully.", res.getMessage());
		assertEquals(StageCode.ASSIGNED_TO_OFFICER.getStage(), res.getStage());
		assertEquals("MVS_OFFICER", res.getOfficerRole());
		assertEquals("o1", res.getPreviousOfficerId());
		assertEquals("o2", res.getAssignedOfficerId());
		assertEquals("o2-name", res.getAssignedOfficerName());

		assertEquals("o2", app.getAssignedOfficerId());
		assertEquals("o2-name", app.getAssignedOfficerName());
		assertEquals("MVS_OFFICER", app.getAssignedOfficerRole());
		assertEquals(StageCode.ASSIGNED_TO_OFFICER.getStage(), app.getStage());
		assertEquals("System", app.getUpdatedBy());
		assertNotNull(app.getAssignedDate());
		assertEquals(false, app.getAssignedDate().isBefore(before));

		ArgumentCaptor<MVSApplicationHistory> history = ArgumentCaptor.forClass(MVSApplicationHistory.class);
		verify(historyRepo).save(history.capture());
		assertEquals("R1", history.getValue().getRegId());
		assertEquals("o1", history.getValue().getVerifiedOfficerId());
		assertEquals("MVS_OFFICER", history.getValue().getVerifiedOfficerRole());
		verify(appRepo).save(app);
	}

	@Test
	void successForSupervisorAndLegalOfficer() {
		app.setAssignedOfficerId("s1");
		app.setAssignedOfficerRole("MVS_SUPERVISOR");
		app.setStage(StageCode.ASSIGNED_TO_SUPERVISOR.getStage());
		assertEquals("s2", service.reassignOfficer(request("R1", "MVS_SUPERVISOR", "s2-name")).getAssignedOfficerId());

		@SuppressWarnings("unchecked")
		Map<String, List<OfficerDetailDTO>> officers = (Map<String, List<OfficerDetailDTO>>) ReflectionTestUtils.getField(service, "officerDetailMap");
		officers.put("MVS_LEGAL_OFFICER", List.of(officer("l1", "MVS_LEGAL_OFFICER"), officer("l2", "MVS_LEGAL_OFFICER")));
		app.setAssignedOfficerId("l1");
		app.setAssignedOfficerRole("MVS_LEGAL_OFFICER");
		app.setStage(StageCode.ASSIGNED_TO_LEGAL_OFFICER.getStage());
		OfficerReassignmentResponseDTO res = service.reassignOfficer(request("R1", "MVS_LEGAL_OFFICER", "l2-name"));
		assertEquals("l2", res.getAssignedOfficerId());
		assertEquals(StageCode.ASSIGNED_TO_LEGAL_OFFICER.getStage(), res.getStage());
	}

	@Test
	void successTrimsInput() {
		assertEquals("o2", service.reassignOfficer(request(" R1 ", " MVS_OFFICER ", " o2-name ")).getAssignedOfficerId());
	}

	@Test
	void successMatchesNameIgnoringCaseAndKeycloakSpacing() {
		// Keycloak user with no last name is stored as "Jane " by fetchUsers
		OfficerDetailDTO jane = officer("o3", "MVS_OFFICER");
		jane.setUserName("Jane ");
		officerMap().put("MVS_OFFICER", List.of(officer("o1", "MVS_OFFICER"), jane));
		assertEquals("o3", service.reassignOfficer(request("R1", "MVS_OFFICER", "JANE")).getAssignedOfficerId());
	}

	@Test
	void multipleOfficersWithSameName() {
		OfficerDetailDTO twin = officer("o4", "MVS_OFFICER");
		twin.setUserName("o2-name");
		officerMap().put("MVS_OFFICER", List.of(officer("o1", "MVS_OFFICER"), officer("o2", "MVS_OFFICER"), twin));
		assertError("MVS-054", "Reassignment failed. More than one officer found with the selected name.",
				request("R1", "MVS_OFFICER", "o2-name"));
	}

	// ---------- get-config officer list ----------

	@Test
	void configOfficerListHasOnlyReassignableRolesWithFullDetails() {
		OfficerDetailDTO jane = officer("o3", "MVS_OFFICER");
		jane.setUserName("Jane ");
		jane.setEmail("jane@example.com");
		jane.setAttributes(Map.of("district", "Kampala"));
		officerMap().put("MVS_OFFICER", List.of(jane));
		officerMap().put("MVS_DISTRICT_OFFICER", List.of(officer("d1", "MVS_DISTRICT_OFFICER")));

		Map<String, List<OfficerDetailDTO>> list = ReflectionTestUtils.invokeMethod(service, "getReassignableOfficers");

		assertEquals(java.util.Set.of("MVS_OFFICER", "MVS_SUPERVISOR", "MVS_LEGAL_OFFICER"), list.keySet());
		OfficerDetailDTO sent = list.get("MVS_OFFICER").get(0);
		assertEquals("o3", sent.getUserId());
		assertEquals("Jane ", sent.getUserName());
		assertEquals("MVS_OFFICER", sent.getUserRole());
		assertEquals("jane@example.com", sent.getEmail());
		assertEquals(Map.of("district", "Kampala"), sent.getAttributes());
		assertEquals(2, list.get("MVS_SUPERVISOR").size());
		assertEquals(0, list.get("MVS_LEGAL_OFFICER").size());
	}

	@Test
	void configOfficerListOnlyForMvsAdminAndOtherFieldsNull() {
		try {
			loginWithRoles("MVS_ADMIN");
			ConfigResponseDTO config = service.getApplicationConfig();
			assertEquals(2, config.getOfficerList().get("MVS_SUPERVISOR").size());
			assertNull(config.getAgeGroupRanges());
			assertNull(config.getDistrictList());
			assertNull(config.getESCALATION_CATEGORIES());
			assertNull(config.getREJECTION_CATEGORIES());

			loginWithRoles("MVS_OFFICER", "MVS_SUPERVISOR");
			assertNull(service.getApplicationConfig().getOfficerList());

			org.springframework.security.core.context.SecurityContextHolder.clearContext();
			assertNull(service.getApplicationConfig().getOfficerList());
		} finally {
			org.springframework.security.core.context.SecurityContextHolder.clearContext();
		}
	}

	@Test
	void configControllerWrapsResponseAndMapsUnexpectedError() {
		ApplicationService mockService = mock(ApplicationService.class);
		ConfigResponseDTO config = new ConfigResponseDTO();
		when(mockService.getApplicationConfig()).thenReturn(config);
		ResponseWrapper<ConfigResponseDTO> res = controller(mockService).getApplicationConfig();
		assertSame(config, res.getResponse());
		assertEquals(CommonConstants.GET_CONFIG_ID, res.getId());

		when(mockService.getApplicationConfig()).thenThrow(new IllegalStateException());
		RequestException ex = assertThrows(RequestException.class, () -> controller(mockService).getApplicationConfig());
		assertEquals("MVS-038", ex.getErrors().get(0).getErrorCode());
	}

	private static void loginWithRoles(String... roles) {
		List<org.springframework.security.core.authority.SimpleGrantedAuthority> authorities = new java.util.ArrayList<>();
		for (String role : roles) {
			authorities.add(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_" + role));
		}
		org.springframework.security.core.context.SecurityContextHolder.getContext().setAuthentication(
				new org.springframework.security.authentication.UsernamePasswordAuthenticationToken("user", null, authorities));
	}

	// ---------- required failure messages ----------

	@Test
	void roleMismatch() {
		assertError("MVS-050", "Reassignment failed. Please select an officer with the same role as the currently assigned officer.",
				request("R1", "MVS_SUPERVISOR", "s1-name"));
	}

	@Test
	void officerInactiveInKeycloak() {
		// "o9" is not in the enabled-officer map, i.e. disabled (or unknown) in Keycloak
		assertError("MVS-048", "Reassignment failed. The selected officer's account is inactive.",
				request("R1", "MVS_OFFICER", "o9-name"));
	}

	@Test
	void officerFromAnotherRoleTreatedAsNotAvailable() {
		assertError("MVS-048", "Reassignment failed. The selected officer's account is inactive.",
				request("R1", "MVS_OFFICER", "s1-name"));
	}

	@Test
	void applicationNotFound() {
		when(appRepo.findById("UNKNOWN")).thenReturn(Optional.empty());
		assertError("MVS-052", "Reassignment failed. Application was not found in MVS.",
				request("UNKNOWN", "MVS_OFFICER", "o2-name"));
	}

	@Test
	void applicationAlreadyProcessed() {
		for (StageCode closed : new StageCode[] { StageCode.APPROVED, StageCode.REJECTED, StageCode.INTERVIEW_SCHEDULED }) {
			app.setStage(closed.getStage());
			assertError("MVS-045", "Reassignment failed. The application has already been processed.",
					request("R1", "MVS_OFFICER", "o2-name"));
		}
	}

	// ---------- other failures (existing messages) ----------

	@Test
	void missingInput() {
		assertError("MVS-044", null, null);
		assertError("MVS-044", "Missing input parameter: regId", request(" ", "MVS_OFFICER", "o2-name"));
		assertError("MVS-044", "Missing input parameter: officerRole", request("R1", null, "o2-name"));
		assertError("MVS-044", "Missing input parameter: officerName", request("R1", "MVS_OFFICER", ""));
	}

	@Test
	void roleNotAllowedForReassignment() {
		for (String role : new String[] { "MVS_DISTRICT_OFFICER", "MVS_EXECUTIVE_DIRECTOR",
				"MVS_SENIOR_REGISTRATION_OFFICER", "MVS_INTERNATIONAL_OFFICER", "mvs_officer" }) {
			assertError("MVS-051", null, request("R1", role, "o2"));
		}
		verify(appRepo, never()).findById(any());
	}

	@Test
	void applicationNotAssigned() {
		app.setAssignedOfficerId(null);
		assertError("MVS-046", null, request("R1", "MVS_OFFICER", "o2-name"));
	}

	@Test
	void noOfficersLoadedForRole() {
		app.setAssignedOfficerRole("MVS_LEGAL_OFFICER");
		app.setStage(StageCode.ASSIGNED_TO_LEGAL_OFFICER.getStage());
		assertError("MVS-047", null, request("R1", "MVS_LEGAL_OFFICER", "l1-name"));
	}

	@Test
	void alreadyAssignedToSameOfficer() {
		assertError("MVS-049", null, request("R1", "MVS_OFFICER", "o1-name"));
	}

	// ---------- controller ----------

	@Test
	void controllerWrapsSuccess() {
		ApplicationService mockService = mock(ApplicationService.class);
		OfficerReassignmentResponseDTO dto = new OfficerReassignmentResponseDTO();
		when(mockService.reassignOfficer(any())).thenReturn(dto);

		ResponseWrapper<OfficerReassignmentResponseDTO> res = controller(mockService).reassignOfficer(wrap(request("R1", "MVS_OFFICER", "o2-name")));
		assertSame(dto, res.getResponse());
		assertEquals(CommonConstants.REASSIGN_OFFICER_ID, res.getId());
	}

	@Test
	void controllerPassesBusinessErrorsThrough() {
		ApplicationService mockService = mock(ApplicationService.class);
		when(mockService.reassignOfficer(any())).thenThrow(new RequestException("MVS-045", "x"));

		RequestException ex = assertThrows(RequestException.class,
				() -> controller(mockService).reassignOfficer(wrap(request("R1", "MVS_OFFICER", "o2-name"))));
		assertEquals("MVS-045", ex.getErrors().get(0).getErrorCode());
	}

	@Test
	void controllerMapsUnexpectedError() {
		ApplicationService mockService = mock(ApplicationService.class);
		when(mockService.reassignOfficer(any())).thenThrow(new IllegalStateException("db down"));

		RequestException ex = assertThrows(RequestException.class,
				() -> controller(mockService).reassignOfficer(wrap(request("R1", "MVS_OFFICER", "o2-name"))));
		assertEquals("MVS-053", ex.getErrors().get(0).getErrorCode());
		assertEquals("Reassignment failed due to an unexpected error. Please try after sometime.", ex.getErrors().get(0).getMessage());
	}

	// ---------- helpers ----------

	private void assertError(String code, String message, OfficerReassignmentRequestDTO req) {
		RequestException ex = assertThrows(RequestException.class, () -> service.reassignOfficer(req));
		assertEquals(code, ex.getErrors().get(0).getErrorCode());
		if (message != null) {
			assertEquals(message, ex.getErrors().get(0).getMessage());
		}
		verify(appRepo, never()).save(any());
		verify(historyRepo, never()).save(any());
	}

	@SuppressWarnings("unchecked")
	private Map<String, List<OfficerDetailDTO>> officerMap() {
		return (Map<String, List<OfficerDetailDTO>>) ReflectionTestUtils.getField(service, "officerDetailMap");
	}

	private static ApplicationController controller(ApplicationService mockService) {
		ApplicationController controller = new ApplicationController();
		ReflectionTestUtils.setField(controller, "applicationService", mockService);
		return controller;
	}

	private static RequestWrapper<OfficerReassignmentRequestDTO> wrap(OfficerReassignmentRequestDTO req) {
		RequestWrapper<OfficerReassignmentRequestDTO> wrapper = new RequestWrapper<>();
		wrapper.setRequest(req);
		return wrapper;
	}

	private static OfficerReassignmentRequestDTO request(String regId, String role, String name) {
		OfficerReassignmentRequestDTO r = new OfficerReassignmentRequestDTO();
		r.setRegId(regId);
		r.setOfficerRole(role);
		r.setOfficerName(name);
		return r;
	}

	private static OfficerDetailDTO officer(String id, String role) {
		OfficerDetailDTO o = new OfficerDetailDTO();
		o.setUserId(id);
		o.setUserName(id + "-name");
		o.setUserRole(role);
		return o;
	}
}
