# ADR-0007: Store images with Cloudinary

- **Status:** Accepted
- **Date:** 2026-12-15
- **Decision Owners:** Project Maintainers
- **Related Decisions:** ADR-0004, ADR-0005, ADR-0006

## 1. Context

Image blocks are now part of the first release. Render deletes uploaded files when the API restarts, so images need a permanent home elsewhere. There is no hosting budget. Only the admin uploads images.

## 2. Decision Drivers

- Free, ideally without a credit card
- Going over a limit does not hide every image on the site
- Images load while the API is asleep
- Easy to move elsewhere later

## 3. Options Considered

### Option A: Cloudinary

#### Advantages

- The free plan needs no card and has no end date
- 25 credits a month; one credit is 1 GB of storage, 1 GB of delivery or 1,000 image changes
- Its limits are described as soft, with a prompt to upgrade
- Resizes images for phones

#### Disadvantages

- One more outside service and secret key
- Resizing uses Cloudinary's own URL format

### Option B: Vercel Blob

#### Advantages

- Already using Vercel for the website

#### Disadvantages

- 1 GB of storage and 10 GB of transfer on the free plan
- Going over a limit blocks access, for up to 30 days

### Option C: Cloudflare R2

#### Advantages

- 10 GB free and no delivery charge

#### Disadvantages

- Use above the free amount is billed
- No resizing included, and more setup
- Whether a card is needed to switch it on is unconfirmed

### Option D: Store images in the database

#### Advantages

- No new service

#### Disadvantages

- Images load through the API, which sleeps
- Uses up the free database space and makes backups larger

## 4. Decision

Option A. The admin's browser sends the image to the API, which checks it and uploads it to Cloudinary. The database stores only the image's ID, URL, size, description and caption. Option B was rejected because one busy month could hide every image, option C because it can lead to charges, and option D because of the sleeping API.

## 5. Consequences

### Positive

- No cost, and images load even when the API is asleep

### Negative / Trade-offs

- Images depend on another company's free plan

### Risks and Mitigations

- **The free plan changes:** keep the original image files, and put uploads behind one Java interface so the provider can be swapped.
- **Unsafe files:** accept only PNG, JPEG and WebP under 10 MB, and check the file's contents, not just its name. Do not accept SVG, which can contain scripts.
- **The secret key leaks:** keep it in the API's environment variables, never in the website.

## 6. Implementation Notes

- A description for screen readers is required before publishing.
- Do not delete an image while a published page still uses it (ADR-0006).
- Check every limit again before launch.

## 7. References

- Relevant documentation: [Roadmap](../planning/roadmap.md)
- Related ADRs: ADR-0004, ADR-0005, ADR-0006
- External technical references: [Cloudinary plans](https://cloudinary.com/documentation/billing_and_plans), [Cloudinary credits](https://cloudinary.com/documentation/developer_onboarding_faq_credits), [Vercel Blob limits](https://vercel.com/docs/vercel-blob/usage-and-pricing), [Cloudflare R2 pricing](https://developers.cloudflare.com/r2/pricing)
