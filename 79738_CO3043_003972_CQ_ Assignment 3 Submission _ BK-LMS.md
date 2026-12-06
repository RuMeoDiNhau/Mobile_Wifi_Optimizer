21:58 6/12/26

79738_CO3043_003972_CQ: Assignment 3 Submission | BK-LMS

Opened: Thứ Ba, 6 tháng 10 2026, 12:00 AM

Due: Thứ Sáu, 25 tháng 12 2026, 11:59 PM

# Assignment 3 - Mobile Application

# Development, Release, and Evaluation

## 1. Assignment Description

Building upon the results of Assignments 1 and 2, each group will complete the development of its mobile application,

distribute the product to users, and evaluate its effectiveness based on actual usage.

The main objective of this assignment is to help students experience the complete process of delivering a mobile

application, from product definition and design to implementation, testing, deployment, and maintenance. The final

product should not only demonstrate technical capabilities but also address the needs of its intended users.

Throughout the development process, groups may refine their original MVP features, UI/UX design, and technical

decisions based on practical constraints or new findings. Any significant changes should be documented with

appropriate explanations.

The assignment consists of three components:

| Component | Weight |
| --- | --- |
| Project Documentation | 20% |

Mobile Application

Implementation

40%

Product Release, Evaluation,

and Improvement

40%

**Total**

**100%**

The evaluation focuses on the completeness and quality of the product rather than the number of implemented

features or the complexity of the selected technologies.

## 2. Project Documentation (20%)

The final report should provide an overview of the completed product, its implementation, and the results obtained

throughout the development process. Existing materials from Assignments 1 and 2 may be reused or referenced where

appropriate.

The following structure is recommended. Groups may adapt the organization of the report to better present their work,

provided that the required information is covered.

### 2.1. Product Overview

Introduce the application, the problem it addresses, its target users, and its value proposition. This section should also

present the final MVP features and explain any significant changes compared to the original product definition in

Assignment 1.

The group should clearly distinguish between implemented features, partially implemented features, and features

planned for future development.



### 2.2. System Architecture and Implementation

Present the architecture of the implemented application using appropriate diagrams and explanations. Depending on

the nature of the product, the documentation should include:

?

Mobile application architecture and major components.

[https://lms.hcmut.edu.vn/mod/assign/view.php?id=734986](https://lms.hcmut.edu.vn/mod/assign/view.php?id=734986)

1/9

21:58 6/12/26

79738_CO3043_003972_CQ: Assignment 3 Submission | BK-LMS

Data flow, state management, and data persistence.

Backend services, databases, and external integrations.

Technologies, frameworks, and libraries used.

Relevant technical decisions and their rationale.

The architecture presented in the report must reflect the actual implementation. The group is expected to explain why

its selected technical approaches are appropriate for the application rather than simply describe the technologies

used.

### 2.3. User Experience

This section presents the main user flows and representative screenshots of the implemented application. Significant

differences between the original Figma design and the final implementation should be explained where applicable.

There is no need to reproduce the entire design case study from Assignment 2.

### 2.4. Development Process and Team Contributions

Describe how the project was organized and developed, including the responsibilities and actual contributions of

individual members, the use of GitHub for project management and collaboration, and significant challenges

encountered during development.

The use of AI in both product development and report preparation must be documented according to Section 5.

### 2.5. Testing and Deployment

Provide an overview of the testing strategy, test results, application deployment, and release process. The

documentation should include relevant testing evidence, backend deployment information, build automation, CI/CD

configurations, and known limitations of the current release.

### 2.6. Product Evaluation and Future Development

Present the findings obtained from user feedback and application monitoring activities described in Section 4.

Based on the collected evidence, the group should discuss the effectiveness of the product, identified problems,

improvements made during development, and priorities for future releases.

### Evaluation Criteria

**Criterion**

**Points**

Product definition and consistency with

previous assignments

5

System architecture and technical decisions 8

Documentation quality, development

process, team contributions, and supporting

7

evidence

**Total**

**20**

There is no mandatory minimum number of pages. The report should be concise, well-structured, technically accurate,

and supported by relevant evidence.

## 3. Mobile Application Implementation (40%)

Each group must develop a functional mobile application based on the MVP defined in the previous assignments. The

submitted application should be sufficiently complete for its intended users to perform the main tasks without assistance

from the development team.



### 3.1. Application Functionality

All core MVP features are expected to be implemented with functioning business logic, appropriate data

management, and complete user flows.

[https://lms.hcmut.edu.vn/mod/assign/view.php?id=734986](https://lms.hcmut.edu.vn/mod/assign/view.php?id=734986)

2/9

21:58 6/12/26

79738_CO3043_003972_CQ: Assignment 3 Submission | BK-LMS

For example, in an expense management application, users should be able to record expenses, retrieve previously

recorded data, and view the corresponding expense summaries. Providing only the associated UI screens or

predefined results does not constitute a complete implementation.

Additional features are encouraged when they contribute to the value of the product. However, priority should be

given to the completeness and reliability of the MVP.

### 3.2. UI/UX Implementation

The implemented application should maintain consistency with the design developed in Assignment 2, particularly

regarding visual identity, navigation, interaction flows, and the overall user experience.

Relevant UI states, such as loading, empty, success, and error states, should be handled appropriately. Changes from

the original design are acceptable when supported by usability considerations, technical limitations, or updated

product requirements.

### 3.3. Application Architecture and Backend Integration

The application must demonstrate appropriate software engineering practices, including maintainable source code

organization, separation of responsibilities, state management, and data management.

Each group must implement and integrate at least one meaningful web service supporting the application's

functionality. Self-developed backends, managed backend platforms, and serverless services are acceptable,

provided that the group demonstrates its own contributions to the backend design and implementation.

The selected technologies and architecture should be appropriate for the scale and requirements of the product.

There is no requirement to use a particular mobile development framework or unnecessarily complex infrastructure.

### 3.4. Mobile-Specific Considerations

During implementation, groups should consider the characteristics and limitations of the mobile environment,

particularly those that directly affect their application.

Relevant considerations may include:

Application lifecycle and state management.

Network availability and connection failures.

Local storage and data synchronization.

Device permissions.

Different screen sizes and device configurations.

Background execution and device resources.

Sensors and other device capabilities.

Not all of these considerations are applicable to every application. The evaluation focuses on how appropriately the

group addresses the conditions relevant to its product.

For example, an application requiring access to the camera or location should appropriately handle situations where

the user denies the required permissions.

### 3.5. Testing and Quality Assurance

Before releasing the application, each group must conduct appropriate testing to verify its functionality and reliability.

Testing should cover the main MVP user flows, critical business logic, invalid inputs, relevant failure scenarios, and

communication with backend services.

Automated testing is expected for critical modules where applicable. Manual testing may be used for scenarios that

are difficult to automate.



The group should document the tested scenarios, expected results, actual results, and identified issues. Code coverage

reports are encouraged but are not subject to a mandatory minimum percentage.

[https://lms.hcmut.edu.vn/mod/assign/view.php?id=734986](https://lms.hcmut.edu.vn/mod/assign/view.php?id=734986)

3/9

21:58 6/12/26

79738_CO3043_003972_CQ: Assignment 3 Submission | BK-LMS

### 3.6. Application Build and Deployment

The following deliverables are required:

A single installable Android APK compatible with Android 13 (API Level 33).

A downloadable link to the application.

Operational backend services required by the application.

Source code and instructions for building and running the project.

An identifiable release version corresponding to the submitted source code.

The application must operate independently of the development team's local environment. If authentication is

required, the group must provide appropriate registration or test-account instructions for evaluation.

Before submission, verify that the APK can be downloaded, installed, and used on a compatible Android device.

### Evaluation Criteria

**Criterion**

**Points**

Completeness and

correctness of MVP

functionality

15

Application architecture

and backend integration

8

UI/UX implementation and

mobile-specific

7

considerations

Testing, reliability, security,

and deployment readiness 10

**Total**

**40**

## 4. Product Release, Evaluation, and Improvement

## (40%)

The development of a mobile application does not end once its implementation is completed. In this part, each group

will distribute its application to actual users, collect feedback and usage data, and evaluate the product based on the

collected information.

The objective is to understand how the product performs outside the development environment and identify

opportunities for further improvement.

### 4.1. Product Distribution and Promotion

Update the landing page developed in Assignment 2 to reflect the released application. The landing page should

provide sufficient information for potential users to understand the product and start using it independently.

Required materials include:

An updated product landing page containing the product description, value proposition, main features, actual

screenshots, download link, installation instructions, and feedback channel.

An A0-sized product showcase poster in PDF format.

A downloadable version of the application distributed to users.

The poster should communicate the product and its benefits rather than present extensive technical documentation.

Physical printing is not required unless separately announced.



Publishing the application on Google Play is encouraged but not mandatory. Direct APK distribution is acceptable for

this assignment.

### 4.2. User Testing and Feedback

Each group must conduct user testing with at least five participants outside the development team. Participants should

represent the intended users of the application as closely as possible.

[https://lms.hcmut.edu.vn/mod/assign/view.php?id=734986](https://lms.hcmut.edu.vn/mod/assign/view.php?id=734986)

4/9

21:58 6/12/26

79738_CO3043_003972_CQ: Assignment 3 Submission | BK-LMS

During the evaluation, participants are expected to directly interact with the implemented application and perform

representative tasks related to its main features. The group should observe their interactions and collect feedback

regarding usability, satisfaction, perceived usefulness, encountered difficulties, and suggestions for improvement.

Appropriate methods include questionnaires, interviews, direct observations, and usability testing. Collecting

questionnaire responses from participants who have not actually used the application does not satisfy this requirement.

### 4.3. Application Monitoring and Usage Metrics

Groups must integrate at least one appropriate application monitoring or analytics tool, such as Firebase Analytics,

Firebase Crashlytics, or Sentry.

The selection of metrics should be based on what the group wants to understand about its product. Examples include:

**Evaluation Objective**

**Possible Metrics**

Understand how users

Feature usage,

interact with the

application

task completion

rate

Drop-off points,

unsuccessful

Identify usability

problems

interactions

Evaluate application

Crashes, errors,

reliability

failed requests

Screen loading

Evaluate application

time, API response

time

performance

Understand continued

usage

Returning users,

usage frequency

The collected information must cover at least one meaningful aspect of user interaction and one relevant aspect of

technical reliability. Application logs and documented user observations may be used to supplement monitoring data.

The group should explain the relevance of the selected metrics, interpret the collected results, and acknowledge any

limitations. Simply integrating an analytics tool or including dashboard screenshots without further analysis is insufficient.

### 4.4. Product Evaluation and Improvement

Based on user feedback and monitoring results, the group should evaluate whether the application has achieved its

intended objectives and identify areas requiring improvement.

The evaluation should address:

Findings regarding the usefulness, usability, and reliability of the product.

Identified problems and their supporting evidence.

Improvements made following the evaluation.

Remaining issues and priorities for future releases.

Where feasible, the group should implement and verify at least one meaningful improvement based on the collected

findings. Unresolved issues should be documented in the project's issue tracker, together with proposed solutions or next

steps.

Positive user feedback or high download counts do not automatically result in higher scores. The evaluation focuses on

the group's ability to collect, interpret, and use evidence to improve its product.

### 4.5. Evaluation Evidence



Supporting evidence must be provided to demonstrate actual user interactions and evaluation activities. This may

include anonymized testing records, survey responses, application screenshots, recordings, monitoring reports, and

documented product improvements.

Groups are responsible for respecting participant privacy, obtaining consent for photographs or recordings, and

avoiding the collection of unnecessary personal information.

[https://lms.hcmut.edu.vn/mod/assign/view.php?id=734986](https://lms.hcmut.edu.vn/mod/assign/view.php?id=734986)

5/9

21:58 6/12/26

79738_CO3043_003972_CQ: Assignment 3 Submission | BK-LMS

### Evaluation Criteria

**Criterion**

**Points**

Product distribution, landing

page, and product showcase 8

User testing, feedback, and

supporting evidence

12

Application monitoring and

analysis of usage metrics

10

Product evaluation,

improvements, and

10

maintenance considerations

**Total**

**40**

## 5. AI Usage, Authorship, and Student Contributions

AI tools may be used to support product development and documentation within the academic integrity policy of the

course. However, students remain responsible for the correctness, quality, and originality of their submitted work.

To support the evaluation of individual and group contributions, the use of AI must be transparently documented in

both the final report and the source code repositories.

### 5.1. AI Contribution Levels

The following classification should be used to describe the level of AI involvement in significant project activities.

| Level | Description |
| --- | --- |
| L0 - Independent Work | The work was completed by students without AI assistance. |

L1 - AI-Assisted Work

AI provided suggestions, explanations, reviews, or debugging assistance. Students

performed the main work.

L2 - AI-Generated with Substantial

AI generated part of the initial work. Students made substantial contributions

Student Contributions

through development, modification, integration, and verification.

L3 - Predominantly AI-Generated

Work

AI generated most of the work, with limited student contribution or modification.

These levels are intended for contribution disclosure and evaluation. They do not override the course policy prohibiting

the submission of work generated entirely or predominantly by AI.

### 5.2. AI Disclosure in the Final Report

The final report must contain an AI Usage and Contribution Statement covering significant AI involvement in product

development, technical decisions, testing, data analysis, and report preparation.

For each relevant activity, the group should identify the AI tool used, its level of involvement, the contributions made

independently by students, and how the resulting work was verified.

The following format is recommended:

**AI Tool**

**and**

**AI Contribution**

**Student Contribution and**

**Component**

**Verification**

**Level**

Suggested

Evaluated alternatives and

System

architecture

ChatGPT

- L1
architectural

alternatives

selected the final

architecture

Claude,

Gemini -

Generated part of

the initial

Developed remaining

logic, modified and tested

Authentication



module

L2

implementation

the implementation

User feedback

None -

L0

None

Independently analyzed

analysis

collected responses

[https://lms.hcmut.edu.vn/mod/assign/view.php?id=734986](https://lms.hcmut.edu.vn/mod/assign/view.php?id=734986)

6/9

21:58 6/12/26

79738_CO3043_003972_CQ: Assignment 3 Submission | BK-LMS

Improved

Report

ChatGPT

Independently prepared

grammar and

readability

introduction

- L1
and verified the content

_The responsible group members should also be identified for each significant contribution._

### 5.3. AI Disclosure in Source Code

Each source code repository must contain an AI_ASSISTANCE.md file documenting significant AI contributions to the

implementation.

The documentation should identify the relevant modules or files, AI contribution levels, student contributions, responsible

members, and verification activities. Relevant commits, pull requests, and testing records may be included as

supporting evidence.

For substantial AI-generated code, appropriate source code comments or references to the corresponding

documentation should be provided.

Routine code completion, minor formatting changes, and insignificant suggestions do not require individual

documentation.

### 5.4. Evaluation of Student Contributions

The declared involvement of AI and the demonstrated contributions of students will be considered when evaluating the

assignment.

Each member is expected to understand the components for which they are responsible, explain relevant technical

decisions, and demonstrate how AI-assisted work was reviewed and verified.

Appropriate use of AI does not automatically result in a lower score. However, work that students cannot adequately

explain, verify, or demonstrate ownership of may not receive full credit under the relevant evaluation criteria.

False declarations, failure to disclose significant AI contributions, and violations of academic integrity will be handled in

accordance with the course and university regulations.

## 6. Source Code and Project Management

Continue using the GitHub Organization established in Assignment 1. The repositories and project management

materials should reflect the actual development process and final status of the product.

Required repository contents include:

Mobile application and backend source code, where applicable.

README files containing setup and execution instructions.

Testing code and supporting evidence.

Build, deployment, and relevant CI configurations.

Release information.

AI contribution documentation.

Sensitive information, such as passwords, private API keys, and signing credentials, must not be committed to source

code repositories.

## 7. Submission Requirements

Each group must submit a single PDF report named GROUP_NAME_report.pdf through the designated assignment

submission page.



The following links must be included in the report:

**Deliverable**

**Requirements**

GitHub Organization and repositoriesSource code and project documentation

GitHub Project

Project activities and final status

[https://lms.hcmut.edu.vn/mod/assign/view.php?id=734986](https://lms.hcmut.edu.vn/mod/assign/view.php?id=734986)

7/9

21:58 6/12/26

79738_CO3043_003972_CQ: Assignment 3 Submission | BK-LMS

Android APK

Downloadable and installable application

Product landing page

Updated and publicly accessible

Product showcase poster

A0-sized PDF

Figma and Behance

References to Assignment 2 deliverables

Testing evidence

Relevant test records and results

User evaluation evidence

Feedback, testing records, and evaluation results

Application monitoring

Relevant metrics and monitoring evidence

AI contribution documentation

Report statement and repository documentation

Before submission, each group is responsible for ensuring that all links are accessible to the lecturer, the application can

be independently installed and evaluated, and the required backend services remain operational.

The submission deadline and late submission policy follow the announcements on the class site.

## 8. Additional Notes

The evaluation prioritizes the completeness, quality, and practical value of the MVP over the number of features.

Advanced technologies and additional infrastructure are encouraged only when they address actual product

requirements.

Paid services and publication on Google Play are not required.

All findings, technical claims, and reported contributions should be supported by appropriate evidence.

Each group is responsible for the submitted product and must be able to explain its development,

implementation, and evaluation.

The expected outcome of this assignment is a working mobile product that the group can confidently demonstrate,

explain, distribute to users, and continue to improve.

### Trạng thái bài nộp

**×**

Bài tập yêu cầu nộp theo nhóm. Bạn là thành viên của nhiều nhóm. Để có thể nộp bài, bạn phải là thành viên của

duy nhất một nhóm. Xin hãy liên hệ với giảng viên để thay đổi cài đặt này.

**Nhóm**

Thành viên của nhiều nhóm

| Số lần làm | Đây là lần làm 1 (Được làm lại 3 lần). |
| --- | --- |
| Trạng thái bài nộp | Không có bài nộp nào cho bài tập này |
| Trạng thái chấm điểm | Chưa chấm điểm |
| Thời gian còn lại | Còn lại 19 Các ngày 2 giờ |
| Chỉnh sửa lần cuối | - |



**Tổ kỹ thuật / Technician**

[https://lms.hcmut.edu.vn/mod/assign/view.php?id=734986](https://lms.hcmut.edu.vn/mod/assign/view.php?id=734986)

8/9

21:58 6/12/26

79738_CO3043_003972_CQ: Assignment 3 Submission | BK-LMS

Email : ddthu@hcmut.edu.vn

_Quý Thầy/Cô chưa có tài khoản (hoặc quên mật khẩu) nhà trường vui lòng liên hệ Trung tâm Dữ liệu & Công nghệ Thông tin,_

_nhà A5 - phòng 107 để được hỗ trợ._

_(For HCMUT account, please contact to : Data and Information Technology Center)_

Email : dl-cntt@hcmut.edu.vn

ĐT (Tel.) : (84-8) 38647256 - 7200

Copyright 2007-2023 BKEL - Phát triển dựa trên Moodle



[https://lms.hcmut.edu.vn/mod/assign/view.php?id=734986](https://lms.hcmut.edu.vn/mod/assign/view.php?id=734986)

9/9
