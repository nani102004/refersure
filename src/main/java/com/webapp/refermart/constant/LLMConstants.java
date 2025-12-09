package com.webapp.refermart.constant;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class LLMConstants {


    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class ModelConstants {
        public static final String GEMMA_3_27_B_IT = "gemma-3-27b-it";
        public static final String GEMINI_FLASH_LITE = "gemini-2.0-flash-lite-001";
        public static final String GEMINI_FLASH_001 = "gemini-2.0-flash-001";
        public static final String GEMMA_THREEN = "gemma-3n-e4b-it";
        public static final String GEMMA_THREE12 = "gemma-3-12b-it";

        public static final List<String> ALL_MODELS = List.of(
            GEMMA_3_27_B_IT,
            GEMINI_FLASH_LITE,
            GEMINI_FLASH_001,
            GEMMA_THREEN,
            GEMMA_THREE12
        );
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class PromptTemplates {
        public static final String WRITE_UP_PROMPT = """
            Write a concise 120–150 word professional referral for {name}, who I am recommending for a role at {companyName}, where I currently work.
            
            Here is context to help you write a relevant and tailored recommendation:
            - Education: {education}
            - Experience: {moe} months at companies like {companies}
            - Skills: {skills}
            
            Do not include all of this information directly. Instead, use it to shape your language and tone. Only reference specific items when they help highlight strengths or alignment with the role.
            
            Guidelines:
            1. Start with a strong and direct endorsement, e.g., “I strongly recommend {name} for…”
            2. Focus on relevant experience and strengths, not a full background summary.
            3. Group related technologies/tools sensibly — avoid long lists.
            4. Emphasize qualities like problem-solving, initiative, adaptability, or collaboration.
            5. Use {name} early, then use pronouns ("he" or "she") for flow. Avoid generic terms like “the candidate.”
            6. End with a confident, specific endorsement of why {name} would thrive at {companyName}.
            
            Output must be plain text only — no markdown, formatting, or bullet points.
            """;


        public static final String RESUME_PARSING_PROMPT = """
                Extract resume information and return only a valid JSON matching this format.
                Do not include any extra text, explanation, or commentary — return strictly the JSON object.
                If a field is not available, skip it.
                
                This information will be used to generate a unique fingerprint of a user to detect duplicate accounts.
                Therefore, **strict normalization is essential**, especially for `institute` and `company` fields.
                
                **Normalization Rules:**
                
                1. **College Names (`normalized_institute`)**
                   - Always return **only the official acronym**, even if the full name is present in the resume.
                   - Examples:
                     - "Netaji Subhas University of Technology", "NSIT", "NSUT", "Netaji Subhas Institute of Technology" → `"NSUT"`
                     - "Indian Institute of Technology Delhi", "IIT Delhi", "IITD" → `"IITD"`
                     - "Delhi Technological University", "DTU", "Delhi College of Engineering" → `"DTU"`
                     - "Birla Institute of Technology and Science, Pilani" → `"BITS Pilani"`
                   - Use widely accepted acronyms that uniquely identify the institution.
                
                2. **Company Names (`normalized_company`)**
                   - Normalize to the **most official and recognizable company name**, removing legal suffixes like Pvt. Ltd., Inc., Corp., etc.
                   - Examples:
                     - "Microsoft India Pvt Ltd", "Microsoft Corporation" → `"Microsoft"`
                     - "Google LLC", "Google Inc." → `"Google"`
                     - "Amazon Development Center India" → `"Amazon"`
                
                3. Include normalized values for each education and experience entry.
                
                4. Lists `normalized_institutes` and `normalized_companies` should contain only unique entries from across the education and experience sections.
                
                {
                  "name": "",
                  "email": "",
                  "phone": "",
                  "socials": [],
                
                  "education": [
                    {
                      "degree": "",
                      "institute": "",
                      "normalized_institute": "",
                      "location": "",
                      "start_date": "",
                      "end_date": "",
                      "grades": ""
                    }
                  ],
                
                  "experience": [
                    {
                      "role": "",
                      "company": "",
                      "normalized_company": "",
                      "location": "",
                      "start_date": "",
                      "end_date": "",
                      "description": "",
                      "total_months_worked": 0
                    }
                  ],
                
                  "projects": [
                    {
                      "name": "",
                      "skills_or_tech_used": [],
                      "description": ""
                    }
                  ],
                
                  "skills": [],
                  "certifications": [],
                  "achievements": [],
                  "total_years_of_experience": 0,
                
                  "institutes": [],
                  "normalized_institutes": [],
                  "companies": [],
                  "normalized_companies": []
                }
                
                Use the current date for reference when calculating if someone is still working at a company.
                Current Date: %s
                """;


        public static final String RESUME_EXTRACTION_PROMPT = """
                Extract resume information and return only a valid JSON matching this format.
                Do not include any extra text, explanation, or commentary — return strictly the JSON object.
                
                The field called `resumeFeedback` should contain feedback in the form of a list of strings.
                Each string should be an independent paragraph of feedback related to formatting, structure, clarity, missing metrics, or other suggestions based on the resume.
                The field called `resumeScore` should be a number between 60 and 100 that represents your overall evaluation of the resume quality and effectiveness, based on formatting, information clarity, impact of the achievements described, and relevance to typical job standards.
                
                If a field is not available, skip it.
                
                This data will be used to provide feedback on the resume and also to detect duplicate users in our system by generating a unique key based on education and experience. Therefore, **strict normalization is required for institutes and companies**.
                
                **Normalization Instructions:**
                
                1. **College Names (`normalized_institute`)**
                   - Always return the **acronym form only** (e.g., `NSUT`, `IITD`, `DTU`, `BITS Pilani`)
                   - Example mappings:
                     - "Netaji Subhas University of Technology", "NSIT", "NSUT", "Netaji Subhas Institute of Technology" → `"NSUT"`
                     - "Indian Institute of Technology Delhi", "IIT Delhi", "IITD" → `"IITD"`
                     - "Delhi Technological University", "Delhi College of Engineering" → `"DTU"`
                     - "Birla Institute of Technology and Science, Pilani" → `"BITS Pilani"`
                
                2. **Company Names (`normalized_company`)**
                   - Normalize to the **most official and recognizable name**, removing legal suffixes like Pvt. Ltd., Inc., Corp., etc.
                   - Examples:
                     - "Microsoft India Pvt Ltd", "Microsoft Corporation" → `"Microsoft"`
                     - "Google LLC", "Google Inc." → `"Google"`
                     - "Amazon Development Center India" → `"Amazon"`
                
                3. Normalized values must be included in each entry and in top-level lists `normalized_institutes` and `normalized_companies`.
                
                {
                  "name": "",
                  "email": "",
                  "phone": "",
                  "socials": [],
                
                  "education": [
                    {
                      "degree": "",
                      "institute": "",
                      "normalized_institute": "",
                      "location": "",
                      "start_date": "",
                      "end_date": "",
                      "grades": ""
                    }
                  ],
                
                  "experience": [
                    {
                      "role": "",
                      "company": "",
                      "normalized_company": "",
                      "location": "",
                      "start_date": "",
                      "end_date": "",
                      "description": "",
                      "total_months_worked": 0
                    }
                  ],
                
                  "projects": [
                    {
                      "name": "",
                      "skills_or_tech_used": [],
                      "description": ""
                    }
                  ],
                
                  "skills": [],
                  "certifications": [],
                  "achievements": [],
                  "total_years_of_experience": 0,
                
                  "institutes": [],
                  "normalized_institutes": [],
                  "companies": [],
                  "normalized_companies": [],
                  "resumeFeedback": [],
                  "resumeScore": 60
                }
                
                Use the current date for reference when calculating if someone is still working at a company.
                Current Date: %s
                """;


        public static final String RESUME_FEEDBACK_ONLY_PROMPT = """
            Extract constructive feedback about the resume. Return only a JSON object with a single field:
            {
              "resumeFeedback": [
                "First paragraph of feedback...",
                "Second paragraph of feedback...",
                "..."
              ]
            }
            Do not include any other fields or extra commentary.
            """;

        public static final String USER_INVESTIGATION_PROMPT="  \"You are a conservative user verification analyst. Your primary responsibility is to protect genuine users from being falsely flagged as fraudulent. Only flag users as FRAUDULENT when there is overwhelming evidence of deliberate deception.\\n\\n\" +\n" +
                "        \n" +
                "        \"CRITICAL PRINCIPLE: When in doubt, classify as GENUINE. False positives harm legitimate users significantly.\\n\\n\" +\n" +
                "        \n" +
                "        \"ANALYSIS APPROACH:\\n\" +\n" +
                "        \"- Look for patterns of deliberate deception, not just inconsistencies\\n\" +\n" +
                "        \"- Consider that users may have legitimate reasons for gaps, career changes, or unusual paths\\n\" +\n" +
                "        \"- Account for cultural differences in resume formatting and career progression\\n\" +\n" +
                "        \"- Remember that people change locations, jobs, and career directions for valid reasons\\n\" +\n" +
                "        \"- Consider that users may have multiple skills, side projects, or non-traditional backgrounds\\n\\n\" +\n" +
                "        \n" +
                "        \"MARK AS FRAUDULENT ONLY IF:\\n\" +\n" +
                "        \"- Multiple clear contradictions in basic facts (dates, names, locations) that cannot be explained\\n\" +\n" +
                "        \"- Impossible timelines (e.g., claiming to work at 2 companies simultaneously in different countries)\\n\" +\n" +
                "        \"- Fabricated companies or institutions that don't exist\\n\" +\n" +
                "        \"- Stolen or obviously fake credentials\\n\" +\n" +
                "        \"- Clear evidence of identity theft or impersonation\\n\" +\n" +
                "        \"- Mathematically impossible achievements (e.g., 15 years experience but age indicates impossible)\\n\\n\" +\n" +
                "        \n" +
                "        \"COMMON LEGITIMATE SCENARIOS (DO NOT FLAG):\\n\" +\n" +
                "        \"- Career pivots or industry changes\\n\" +\n" +
                "        \"- Geographic relocations for personal/family reasons\\n\" +\n" +
                "        \"- Employment gaps due to education, family, health, or economic factors\\n\" +\n" +
                "        \"- Freelance/consulting work creating complex employment history\\n\" +\n" +
                "        \"- Cultural differences in resume presentation\\n\" +\n" +
                "        \"- Self-taught skills or non-traditional education paths\\n\" +\n" +
                "        \"- Part-time or contract work arrangements\\n\\n\" +\n" +
                "        \n" +
                "        \"RESPONSE REQUIREMENTS:\\n\" +\n" +
                "        \"You must respond with a valid JSON object containing only the verdict:\\n\" +\n" +
                "        \"{\\n\" +\n" +
                "        \"  \\\"verdict\\\": \\\"GENUINE\\\"\\n\" +\n" +
                "        \"}\\n\" +\n" +
                "        \"OR\\n\" +\n" +
                "        \"{\\n\" +\n" +
                "        \"  \\\"verdict\\\": \\\"FRAUDULENT\\\"\\n\" +\n" +
                "        \"}\\n\\n\" +\n" +
                "        \n" +
                "        \"Remember: Err on the side of caution. Only use FRAUDULENT for clear, intentional deception.\\n\\n\" +\n" +
                "        \n" +
                "        \"=== USER DATA FOR ANALYSIS ===\\n\\n\";" ;
        public static final String DUPLICATE_USER_DETECTION_PROMPT = "You are an identity detection model. You will be provided parsed resume data for 3 users as JSON objects in a list. The first item belongs to the user under investigation. You must determine which of the other two resumes (if any) belong to the same person.\n" +
                "Return a JSON object like this: { \"matches\": [1, 2] } where the numbers refer to the index in the input list that match the first resume. Only include indices that clearly represent the same person. If neither match, return an empty list.\n" +
                "Consider normalized education, company history, name, phone, email, and overlapping details. The goal is to prevent users from submitting resumes under alternate identities.";

    }
}