# ADR-0005: Free hosting for the first release

- **Status:** Accepted
- **Date:** 2026-12-15
- **Decision Owners:** Project Maintainers
- **Related Decisions:** None

## 1. Context

AbodeBase needs a public home, and there is no hosting budget. The site has three parts to run: the Next.js website, the Spring Boot API and a MySQL database. Free plans have limits that affect the design, so this is worth settling before deployment.

## 2. Decision Drivers

- Costs nothing, ideally without a credit card
- Visitors can read quickly, even if a free server has gone to sleep
- Keeps Java, MySQL and Flyway
- Easy to move if a free plan ends

## 3. Options Considered

### Option A: Vercel, Render and TiDB Cloud Starter

#### Advantages

- Each has a free plan, and each part is managed for us
- TiDB works with MySQL tools and supports foreign keys

#### Disadvantages

- Render's free server sleeps after 15 minutes without traffic and takes about a minute to wake
- TiDB is MySQL-compatible, not MySQL itself

### Option B: One free virtual server (Oracle Cloud)

#### Advantages

- Runs real MySQL

#### Disadvantages

- We would manage security updates, HTTPS, backups and failures ourselves

### Option C: Vercel, Render and a free PostgreSQL database

#### Advantages

- More free providers to choose from

#### Disadvantages

- Migrations and local setup must change from MySQL

### Option D: Azure SQL Database

#### Advantages

- Generous free storage: 32 GB per database
- Experience with Microsoft's cloud

#### Disadvantages

- It is Microsoft SQL Server, not MySQL, so migrations, driver and local setup must change
- The free monthly allowance is limited by compute time, and the database pauses until the next month when it runs out
- Choosing the wrong setting can lead to charges

## 4. Decision

Option A, with published pages stored in advance by Next.js so reading does not wait for the API. Option B adds too much server work for a first launch. Option C is the fallback if TiDB proves unsuitable. Option D would mean changing database type for no clear gain.

## 5. Consequences

### Positive

- No monthly cost
- Visitors can keep reading published pages while the API is asleep

### Negative / Trade-offs

- The first admin login after a quiet period can take about a minute
- A restart logs the admin out, because sessions are held in memory

### Risks and Mitigations

- **A free plan changes or ends:** package the API with Docker, keep settings in environment variables, and test restoring a backup elsewhere.
- **TiDB behaves differently from MySQL:** run every migration and test against it during the trial deployment. If it fails, switch to Option C in a new ADR.
- **The admin is logged out while editing:** keep unsaved changes in the browser.
- **The API needs more memory than the plan allows:** do a trial deployment right after Milestone 1, not at launch.

## 6. Implementation Notes

- Vercel's free plan is for non-commercial use, so adverts or paid features would need a new decision.
- Do not store uploaded images on Render: its files are lost on restart.
- Aiven's free MySQL is not an option. It is closed to new services, and existing ones end on 2026-12-21.
- Check every limit again before launch.

## 7. References

- Relevant documentation: [Roadmap](../planning/roadmap.md)
- Related ADRs: none
- External technical references: [Render free plan](https://render.com/docs/free), [TiDB Cloud plans](https://docs.pingcap.com/tidbcloud/select-cluster-tier/), [TiDB foreign keys](https://docs.pingcap.com/tidb/dev/foreign-key/), [Vercel fair use](https://vercel.com/docs/limits/fair-use-guidelines), [Azure SQL free offer](https://learn.microsoft.com/en-us/azure/azure-sql/database/free-offer), [Aiven free MySQL retirement](https://aiven.io/free-mysql-database-retired)
