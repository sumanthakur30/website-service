package com.sugamflow.school.website.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sugamflow.school.common.tenant.TenantContext;
import com.sugamflow.school.common.tenant.TenantScope;
import com.sugamflow.school.website.integration.SubscriptionEntitlementsClient;
import com.sugamflow.school.website.persistence.entity.WebsiteDomain;
import com.sugamflow.school.website.persistence.entity.WebsiteSite;
import com.sugamflow.school.website.persistence.repo.WebsiteDomainRepository;
import com.sugamflow.school.website.persistence.repo.WebsiteSiteRepository;
import com.sugamflow.school.website.web.dto.WebsiteResolveResponse;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class WebsiteResolveServiceTest {

  private WebsiteDomainRepository domainRepository;
  private WebsiteSiteRepository siteRepository;
  private SubscriptionEntitlementsClient entitlementsClient;
  private WebsiteResolveService service;

  @BeforeEach
  void setUp() {
    domainRepository = mock(WebsiteDomainRepository.class);
    siteRepository = mock(WebsiteSiteRepository.class);
    entitlementsClient = mock(SubscriptionEntitlementsClient.class);
    service =
        new WebsiteResolveService(
            domainRepository,
            siteRepository,
            new ObjectMapper(),
            entitlementsClient,
            "https://erp.sugamflow.com/login",
            "");
  }

  @AfterEach
  void tearDown() {
    TenantContext.clear();
  }

  @Test
  void normalizeHost_stripsSchemePortAndPath() {
    assertEquals(
        "hcpschool.com", WebsiteResolveService.normalizeHost("https://HCPSchool.com:443/home"));
    assertEquals("hcp.localhost", WebsiteResolveService.normalizeHost("hcp.localhost:4200"));
    assertEquals("www.hcpschool.com", WebsiteResolveService.normalizeHost("WWW.hcpschool.com."));
  }

  @Test
  void resolveByHost_returnsDefaultSiteFlag() {
    UUID siteId = UUID.randomUUID();
    WebsiteDomain domain = new WebsiteDomain();
    domain.setId(UUID.randomUUID());
    domain.setOrganizationId("HCP-01");
    domain.setSiteId(siteId);
    domain.setHost("campus2.hcpschool.com");
    domain.setStatus("ACTIVE");

    WebsiteSite campus = site(siteId, "HCP-01", "north", false);
    when(domainRepository.findByHostIgnoreCaseAndStatus("campus2.hcpschool.com", "ACTIVE"))
        .thenReturn(Optional.of(domain));
    when(siteRepository.findById(siteId)).thenReturn(Optional.of(campus));

    WebsiteResolveResponse resolved = service.resolveByHost("campus2.hcpschool.com");
    assertFalse(resolved.defaultSite());
    assertEquals("north", resolved.branchId());
    assertEquals(siteId.toString(), resolved.siteId());
  }

  @Test
  void requireEditableSite_usesExplicitSiteIdThenTenantBranchThenDefault() {
    UUID campusId = UUID.randomUUID();
    WebsiteSite campus = site(campusId, "HCP-01", "north", false);
    WebsiteSite main = site(UUID.randomUUID(), "HCP-01", "main", true);

    when(siteRepository.findById(campusId)).thenReturn(Optional.of(campus));
    when(siteRepository.findByOrganizationIdAndBranchId("HCP-01", "north"))
        .thenReturn(Optional.of(campus));
    when(siteRepository.findByOrganizationId("HCP-01")).thenReturn(Optional.of(main));

    assertEquals(campusId, service.requireEditableSite("HCP-01", campusId.toString()).getId());

    TenantContext.set(new TenantScope("HCP-01", "north", null, null, null));
    assertEquals(campusId, service.requireEditableSite("HCP-01", null).getId());

    TenantContext.clear();
    assertTrue(service.requireEditableSite("HCP-01", null).isDefaultSite());
  }

  @Test
  void requireEditableSite_rejectsInvalidUuidAndCrossTenantSiteId() {
    UUID otherTenantSite = UUID.randomUUID();
    WebsiteSite other = site(otherTenantSite, "OTHER-ORG", "main", true);
    when(siteRepository.findById(otherTenantSite)).thenReturn(Optional.of(other));

    ResponseStatusException badId =
        assertThrows(
            ResponseStatusException.class,
            () -> service.requireEditableSite("HCP-01", "not-a-uuid"));
    assertEquals(HttpStatus.BAD_REQUEST, badId.getStatusCode());

    ResponseStatusException crossTenant =
        assertThrows(
            ResponseStatusException.class,
            () -> service.requireEditableSite("HCP-01", otherTenantSite.toString()));
    assertEquals(HttpStatus.NOT_FOUND, crossTenant.getStatusCode());
  }

  @Test
  void updateNavigation_persistsNavigationOnSelectedSite() {
    UUID siteId = UUID.randomUUID();
    WebsiteSite campus = site(siteId, "HCP-01", "north", false);
    when(siteRepository.findById(siteId)).thenReturn(Optional.of(campus));
    when(siteRepository.save(any(WebsiteSite.class))).thenAnswer(inv -> inv.getArgument(0));

    List<Map<String, Object>> nav = List.of(Map.of("label", "Admissions", "path", "/admission"));
    List<Map<String, Object>> saved = service.updateNavigation("HCP-01", siteId.toString(), nav);

    assertEquals(1, saved.size());
    assertTrue(campus.getNavigationJson().contains("Admissions"));
  }

  private static WebsiteSite site(UUID id, String orgId, String branchId, boolean isDefault) {
    WebsiteSite site = new WebsiteSite();
    site.setId(id);
    site.setOrganizationId(orgId);
    site.setBranchId(branchId);
    site.setDefaultSite(isDefault);
    site.setStatus("ACTIVE");
    site.setTemplateCode("classic-school");
    site.setDisplayName("Holly Cross");
    site.setThemeJson("{}");
    site.setHomepageJson("[]");
    site.setNavigationJson("[]");
    site.setSeoJson("{}");
    site.setCreatedAt(Instant.now());
    site.setUpdatedAt(Instant.now());
    return site;
  }
}
