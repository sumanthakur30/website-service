package com.sugamflow.school.website.web;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.sugamflow.school.website.service.WebsiteAnalyticsService;
import com.sugamflow.school.website.service.WebsiteMarketplaceService;
import com.sugamflow.school.website.service.WebsiteResolveService;
import com.sugamflow.school.website.web.dto.WebsiteResolveResponse;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

class WebsitePublicControllerTest {

  @Test
  void sitemapXmlAndRobotsTxtUseSitemapXmlEndpoint() {
    WebsiteResolveService resolveService = mock(WebsiteResolveService.class);
    WebsiteAnalyticsService analyticsService = mock(WebsiteAnalyticsService.class);
    WebsiteMarketplaceService marketplaceService = mock(WebsiteMarketplaceService.class);

    WebsiteResolveResponse site =
        new WebsiteResolveResponse(
            "HCP-01",
            "main",
            UUID.randomUUID().toString(),
            "hcpschool.com",
            "ACTIVE",
            "classic-school",
            "Holly Cross",
            "https://erp.sugamflow.com/login",
            "",
            Map.of(),
            List.of(),
            List.of(Map.of("path", "/about")),
            Map.of(),
            true);
    when(resolveService.resolveByHost("hcpschool.com")).thenReturn(site);

    WebsitePublicController controller =
        new WebsitePublicController(
            resolveService,
            analyticsService,
            marketplaceService,
            RestClient.builder(),
            "http://127.0.0.1:0");

    String xml = controller.sitemapXml("hcpschool.com");
    assertTrue(xml.startsWith("<?xml version=\"1.0\" encoding=\"UTF-8\"?>"));
    assertTrue(xml.contains("<loc>https://hcpschool.com/admission</loc>"));
    assertTrue(xml.contains("<loc>https://hcpschool.com/about</loc>"));

    String robots = controller.robots("hcpschool.com");
    assertTrue(
        robots.contains("Sitemap: https://hcpschool.com/api/website/public/sitemap.xml?host=hcpschool.com"));
  }
}
