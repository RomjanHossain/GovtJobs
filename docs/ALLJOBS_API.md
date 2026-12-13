# All Jobs (Teletalk) - API Reference

Gathered from the production SPA bundle (`https://alljobs.teletalk.com.bd/assets/index-6be20e0a.js`
and its 246 lazy chunks) and verified against the live API on 2026-12-13.

## Hosts

| Purpose | URL |
|---|---|
| API base | `https://alljobs.teletalk.com.bd/api/v1` |
| Media (images, PDFs) | `https://alljobs.teletalk.com.bd/media/<path>` |

Version segment is `v1`.

## Response envelope

Every JSON endpoint answers in this envelope:

```json
{
  "status": "success",
  "statusCode": 200,
  "message": { "en": "…", "bn": "…" },
  "count": 43,
  "<data key>": []
}
```

Errors keep the same shape with `status: "error"`:

```json
{ "status": "error", "statusCode": 400, "message": { "en": "Authorization token not found!", "bn": "অনুমোদন টোকেন পাওয়া যায়নি!" } }
```

## Auth

Protected endpoints need `Authorization: Bearer <token>`.
Token comes from `POST /users/login` (job seeker) or `POST /users/recruiter-login` (recruiter).

Login body (verified from the login page chunk):

```json
{ "email": "you@example.com", "password": "…" }
```

or, for a phone number (88 + number):

```json
{ "phone_number": "8801XXXXXXXXX", "password": "…" }
```

The login response contains a `token` string (exact nesting is server-side; search the JSON for `token`).

## Verified examples (live, 2026-12-13)

### GET /govt-jobs/org-list?page=1&limit=3 - public

Returns all government organizations that currently have jobs (limit is effectively ignored).

```json
{
  "status": "success", "statusCode": 200,
  "message": { "en": "Government organization job list fetch successful", "bn": "…" },
  "count": 43,
  "govtOrgJobs": [
    {
      "id": 1189, "name": "Ministry Of Land( MINLANDIR)", "name_bn": "ভূমি মন্ত্রণালয়",
      "short_name": " MINLANDIR", "logo": "public/recruiter/organization/logo/gov-job-organization-logo-1797135250880.png",
      "website": "https://minland.gov.bd/",
      "created_at": "2026-12-13T04:14:10.885Z", "job_created_at": "2026-12-13T04:15:52.680Z",
      "govt_jobs": [ { "id": 15684, "job_title": "Surveyor", "job_title_bn": "সার্ভেয়ার", "organization_id": 1189 } ]
    }
  ]
}
```

### GET /govt-jobs/list?orgId=729&skipLimit=YES - public

```json
{
  "status": "success", "statusCode": 200, "count": 6,
  "govtJobs": [
    {
      "id": 15682, "job_title": "Office Assistant", "job_title_bn": "অফিস সহায়ক",
      "job_id": "GJOB15682", "application_site": "https://hed.teletalk.com.bd/",
      "vacancy": "59", "vacancy_not_specific": false,
      "published_date": "2026-12-10T04:00:00.000Z", "deadline_date": "2026-12-31T10:00:00.000Z",
      "view_count": 3861, "organization_id": 729,
      "job_utilities_govtorganization": { "id": 729, "name": "Health Engineering Department (HED)", "short_name": "HED", "logo": "recruiter/organization/logo/DGFPMAG_yxPTkSf.png", "website": "http://www.hed.gov.bd/" }
    }
  ]
}
```

### GET /govt-jobs/admit-card-list?page=1&limit=2 - public

```json
{ "status": "success", "statusCode": 200, "count": 0, "govtJobs": [] }
```

Same `govtJobs` item shape as the list above (currently empty in production).

### GET /notices/urgent-list - public

```json
{ "status": "success", "statusCode": 200, "count": 0, "notices": [] }
```

### GET /notices/no-of-new-item - public

```json
{ "status": "success", "statusCode": 200,
  "details": { "noOfNewNotice": 0, "noOfUrgentNotice": 0, "noOfNewNotification": 1 } }
```

### GET /govt-jobs/public-details?id=15682 - public

Works with no token (verified 2026-12-13). Abbreviated real response:

```json
{
  "status": "success", "statusCode": 200,
  "message": { "en": "Government job fetch successful", "bn": "…" },
  "details": {
    "id": 15682, "job_title": "Office Assistant", "job_title_bn": "অফিস সহায়ক",
    "job_id": "GJOB15682", "job_type": 1, "vacancy": "59", "gender": 3,
    "min_age": 18, "max_age": 32,
    "application_site": "https://hed.teletalk.com.bd/",
    "advertisement_file": "public/uploads/governments/jobs/advertisement-1796877110825.pdf",
    "published_date": "2026-12-10T04:00:00.000Z", "deadline_date": "2026-12-31T10:00:00.000Z",
    "advertisement_no": "45.02.0000.010.06.001.26-4429",
    "advertisement_published_date": "2026-12-07",
    "admit_card": false, "is_result": false, "is_notice": false,
    "job_source": "https://hed.teletalk.com.bd/",
    "admit_card_upload": null, "download_url": null,
    "admit_card_text": null, "result_upload": null, "notice_upload": null,
    "notice_download_url": null, "notice_text": null,
    "view_count": 3879, "status": 5,
    "job_utilities_govtorganization": { "id": 729, "name": "Health Engineering Department (HED)", "short_name": "HED", "logo": "recruiter/organization/logo/DGFPMAG_yxPTkSf.png", "website": "http://www.hed.gov.bd/", "details": "…long Bangla history…" },
    "package_wise_govt_jobs": [
      { "id": 15693, "job_id": 15682, "package_id": 2, "start_date": "2026-12-10", "end_date": "2026-12-31",
        "govt_job_package": { "name": "Hot Job", "description": "Hot Job" } }
    ]
  }
}
```

PDF-bearing fields in `details`: `advertisement_file`, `admit_card_upload`, `result_upload`, `notice_upload`
(plus external link fields `download_url`, `notice_download_url` and HTML text fields
`admit_card_text`, `notice_text`). Files are served from the media host - verified:
`https://alljobs.teletalk.com.bd/media/public/uploads/governments/jobs/advertisement-1796877110825.pdf`
returns `200 application/pdf` (1.8 MB). No login needed.

### GET /govt-jobs?page=1&limit=3&status=5 - auth required

Without a token: `400 Authorization token not found!`

### GET /published-jobs - does not exist (404)

## Endpoint inventory

Auth column: **open** = verified without token, **bearer** = requires `Authorization: Bearer`,
**mixed** = some variants open (verified ones marked).

### Auth & account

| Method | Path | Auth |
|---|---|---|
| POST | /users/login | open |
| POST | /users/verify-login | open |
| POST | /users/register/send | open |
| POST | /users/register | open |
| POST | /users/forgot-password | open |
| POST | /users/reset-password | open |
| POST | /users/login-by-facebook | open |
| POST | /users/login-by-google | open |
| POST | /users/register-by-social | open |
| POST | /users/verify-user-name | open |
| PUT | /users/update-email | bearer |
| PUT | /users/update-password | bearer |
| PUT | /users/update-phone | bearer |
| POST | /users/verify-password | bearer |
| POST | /otps/send | open |
| POST | /otps/send-email-verify-url | open |
| PUT | /otps/verify-email | open |
| PUT | /otps/verify-phone | open |

### Government jobs

| Method | Path | Notes |
|---|---|---|
| GET | /govt-jobs?page=&limit=&searchKeyword=&postedStart=&postedEnd=&status= | bearer; `status=5` = open jobs |
| GET | /govt-jobs/public-details?id= | open (verified); full detail incl. PDF fields |
| GET | /govt-jobs/org-list?page=&limit=&searchKeyword= | open |
| GET | /govt-jobs/list?orgId=&skipLimit=YES&allow= | open |
| GET | /govt-jobs/admit-card-list?page=&limit= | open |
| GET | /govt-jobs/{id} | bearer (admin) |
| PUT | /govt-jobs/update | bearer (admin) |
| PUT | /govt-jobs/update-status | bearer (admin) |
| GET | /govt-organizations?page= | bearer |
| GET | /govt-organizations/{id} | bearer |
| POST | /govt-organizations/create | bearer |
| PUT | /govt-organizations/update | bearer |
| GET | /govt-job-packages?page= | bearer |
| GET | /govt-job-packages/{id} | bearer |
| POST | /govt-job-packages/create | bearer |
| PUT | /govt-job-packages/update | bearer |
| GET | /govt-job-packages | bearer |
| GET | /govt-job-packages/list?skipLimit=YES | bearer |
| POST | /package-wise-govt-jobs/create | bearer |
| PUT | /package-wise-govt-jobs/update | bearer |
| GET | /package-wise-govt-jobs/valid | bearer |
| GET | /organization-types/list | open |

Public detail PDFs are served from the media host, e.g.
`https://alljobs.teletalk.com.bd/media/<admit_card_upload>` (rendered in an iframe on the site).
The detail JSON carries fields such as `admit_card_upload`, `admit_card_text`, `advertisement_no`.

### Notices, FAQ, content

| Method | Path | Auth |
|---|---|---|
| GET | /notices/urgent-list | open |
| GET | /notices/no-of-new-item | open |
| GET | /notices?page=&limit= | bearer |
| GET | /notices/{id} | bearer |
| POST | /notices/create | bearer (admin) |
| PUT | /notices/update | bearer (admin) |
| GET | /faqs?page=&limit= | bearer |
| GET | /faqs/{id} | bearer |
| POST | /faqs/create | bearer (admin) |
| PUT | /faqs/update | bearer (admin) |
| GET | /blog-posts?page= | bearer/mixed |
| GET | /blog-posts/list?page=1&limit=3 | open |
| GET | /blog-posts/public-details?id= | open |
| POST | /blog-posts/create | bearer (admin) |
| PUT | /blog-posts/update | bearer (admin) |
| GET | /blog-videos?page= | bearer |
| GET | /blog-categories/list?skipLimit=YES | open |
| GET | /tenders?page= | open |
| GET | /tenders/{id} | open |
| GET | /tender-documents?tenderId= | open |
| POST | /tender-documents/create | bearer (admin) |
| DELETE | /tender-documents/remove | bearer (admin) |
| POST | /feedbacks | open |

### Job seeker profile & resume

| Method | Path |
|---|---|
| GET | /job-seeker-profiles/details |
| PUT | /job-seeker-profiles/update |
| PUT | /job-seeker-profiles/update-personal-info |
| PUT | /job-seeker-profiles/update-address-info |
| GET | /job-seeker-profiles/resume |
| GET | /job-seeker-profiles/public-details |
| GET | /job-seeker-profiles/total-list |
| GET | /job-seeker-profiles/info |
| PUT | /job-seeker-profiles/update-profile-picture |
| PUT | /job-seeker-profiles/notification-settings/update |
| GET | /job-seeker-profiles/cv-pdf?template=template{N} |
| GET | /job-seeker-profiles/download-cv-pdf?user_id=&job_id= |
| GET | /job-seeker-profiles/preview?user_id=&job_id= |
| GET | /job-seeker-resumes?page=&limit=&searchKeyword=&jobType=&empType=&gender=&maritalStatus=&minExp=&maxExp= |
| GET | /job-seeker-resumes/{id} |
| GET | /job-seeker-informations |
| GET | /job-seeker-educations/common-list |
| GET | /job-seeker-educations/details |
| PUT | /job-seeker-educations/update |
| PUT | /job-seeker-educations/reset |
| PUT | /job-seeker-educations/verify |
| PUT | /job-seeker-educations/re-verify |
| GET | /job-seeker-educations/board-list |
| CRUD | /job-seeker-experiences |
| CRUD | /job-seeker-trainings |
| CRUD | /job-seeker-languages |
| CRUD | /job-seeker-certificates |
| CRUD | /job-seeker-references |
| CRUD | /job-seeker-skills |
| CRUD | /job-seeker-graduation |
| GET | /notifications/list?page=&limit= |
| POST | /wishlists/create |
| GET | /wishlists/list?page= |
| DELETE | /wishlists/remove |
| POST | /organization-followers/create |
| GET | /organization-followers/list?page= |
| DELETE | /organization-followers/unfollow |

`CRUD` = `GET ?page=`, `GET /{id}`, `POST /create`, `PUT /update`, `DELETE /remove`.

### Private jobs & applications

| Method | Path |
|---|---|
| GET | /private-jobs?skipLimit=YES |
| GET | /private-jobs/{id} |
| GET | /private-jobs/details?id= |
| GET | /private-jobs/public-details?id= |
| GET | /private-jobs/cat-list?page=1&limit=10 |
| GET | /private-jobs/hot-list?recruitor=&page= |
| GET | /private-jobs/list?skipLimit=YES&catId= |
| GET | /private-jobs/list?skipLimit=YES&recruitor=&org= |
| GET | /private-jobs/recruiter-list?page= |
| GET | /private-jobs/recruiter-hot-list |
| POST | /private-jobs/create |
| PUT | /private-jobs/update |
| PUT | /private-jobs/update-candidate-info |
| PUT | /private-jobs/update-other-info |
| GET | /private-job-applies?page= |
| GET | /private-job-applies/list?page= |
| POST | /private-job-applies/create |
| PUT | /private-job-applies/update |
| DELETE | /private-job-applies/remove |
| PUT | /private-job-applies/short |
| POST | /govt-job-applies |
| POST | /job-post/create |
| GET | /published-jobs (404 - not implemented) |

### Utilities

| Method | Path |
|---|---|
| CRUD | /districts |
| GET | /districts/divisions?skipLimit=YES |
| CRUD | /thanas |
| CRUD | /universities |
| GET | /job-utilities-categories/list |
| GET | /job-utilities-skills |
| GET | /job-utilities-quotas |
| GET | /job-utilities-universities |
| GET | /industry-types |
| GET | /industry-types/job-list?id=&page= |
| GET | /industry-types/list |
| GET | /company-categories/common-list?skipLimit=YES |
| GET | /company-categories/list?skipLimit=YES |
| CRUD | /skills |

### Subscription & payments

| Method | Path |
|---|---|
| GET | /subscription-packages?page= |
| GET | /subscription-packages/{id} |
| POST | /subscription-packages/create |
| PUT | /subscription-packages/update |
| GET | /subscription-packages/list?skipLimit=YES |
| POST | /subscribers/create |
| GET | /users/premium?page=&limit= |
| GET | /payments?page= |

### Recruiter & admin

| Method | Path |
|---|---|
| GET | /recruiter-profiles/details |
| PUT | /recruiter-profiles/update |
| GET | /recruiter-profiles/legal |
| PUT | /recruiter-profiles/other |
| DELETE | /recruiter-profiles/remove-gallery |
| PUT | /recruiter-profiles/remove-optinal-doc-or-image |
| GET | /recruiter-profiles/list-for-dropdown?skipLimit=YES |
| GET | /recruiter-profiles/job-total-list |
| GET | /recruiter-profiles/staff-list?page=&limit= |
| POST | /recruiter-profiles/staff-register |
| PUT | /recruiter-profiles/update-staff-status |
| GET | /recruiter-profiles/{id} |
| CRUD | /recruiter-key-persons |
| GET | /recruiter-key-persons?recruitor= |
| GET | /recruiter-key-persons/details?id=&recruitor= |
| PUT | /recruiter-key-persons/update-status |
| POST | /users/recruiter-login |
| POST | /users/recruiter-register |
| PUT | /users/recruiter-update-password |
| POST | /users/verify-recruiter-password |
| POST | /otps/recruiter-register/send |
| GET | /recruiter-profiles/admin/recruiter-register |
| PUT | /recruiter-profiles/update-job-posting-status |
| POST | /admin/staff-create |
| GET | /admin/staff-list?page= |
| PUT | /admin/update-staff-status |
| GET | /audit-logs?page=&limit=&searchKeyword= |
| GET | /errors?page=&limit=&searchKeyword= |
| CRUD | /private-job-packages |
| GET | /private-jobs/list?recruitor= |

### Districts / Thanas / Universities

`GET /districts?page=`, `GET /districts?skipLimit=YES`, `GET /districts/{id}`, `POST /districts/create`,
`PUT /districts/update`, `DELETE /districts/delete`, `GET /districts/divisions?skipLimit=YES`,
same pattern for `/thanas` and `/universities`, plus `/subject-management` (education subjects/boards).

## Implementation notes

- Dates are UTC ISO-8601 strings (`2026-12-31T10:00:00.000Z`); some fields are date-only
  (`2026-12-31`). `deadline_date` on a job is the natural expiry for cached application PDFs.
- The site renders admit-card/advertisement PDFs from the media host in an iframe:
  `${MEDIA}/${admit_card_upload}` - and these files are public.
- Public browsing without login is possible via `org-list`, `list?orgId=`, `public-details`,
  `admit-card-list` and the notice counters. A token is only needed for personalized features
  (profile, resume/CV, wishlists, applications) and the filtered `govt-jobs` listing.
- The Android app caches job detail JSON and downloaded PDFs on disk; entries are dropped when
  the job's `deadline_date` passes or the user's retention window (1/2/3 months) is exceeded.
