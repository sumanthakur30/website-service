# website-service

Platform Website CMS engine for SugamFlow. School (`classic-school`) and later Astrology (`jyotish-site`) are **tenants + templates**, not separate CMS products.

```
Super Admin → Business → Tenant → Website module → public domain
```

## Status

This repo is extracted from `sugamflow-school-erp` (`services/website-service`). Production still deploys from the school stack (`docker-compose.school.ec2-rds.yml`) until cutover.

- **Compile:** still uses parent `school-services` + `school-common` while it lives in that monorepo.
- **Runtime:** `/api/website/**` via gateway (`GATEWAY_SCHOOL_WEBSITE_URI`).
- **Do not** put JhaAstro pages in Holly Cross (HCP-01). Keep [jhaastro.com](https://jhaastro.com) on Next.js `/admin` until an `ASTROLOGY` tenant applies `jyotish-site`.

## Templates

| Code | Vertical | Notes |
|------|----------|--------|
| `classic-school` | School | Live on hcpschool.com |
| `modern-campus` | School | Catalog option |
| `jyotish-site` | Astrology | Seeded in Flyway V21 — apply per tenant, do not overwrite HCP |

## Next

1. Add `business_type` `ASTROLOGY` and assign `FEATURE_WEBSITE` / `FEATURE_WEBSITE_CMS`.
2. Register `jhaastro.com` in Super Admin → Website Domains for that org.
3. Apply template `jyotish-site` in Website CMS.
4. Standalone Maven parent (drop school POM) when this repo becomes the deploy source.
