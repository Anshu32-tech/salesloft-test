export interface LaborLawRuleCreateRequest {
  facilityId: number;
  region: string;
  effectiveDate: string;
  ruleType: string;
  ruleValue: string;
  description?: string;
}

export interface LaborLawRuleUpdateRequest {
  facilityId: number;
  region: string;
  effectiveDate: string;
  ruleType: string;
  ruleValue: string;
  description?: string;
}

export interface LaborLawRuleResponse {
  id: number;
  facilityId: number;
  region: string;
  effectiveDate: string;
  ruleType: string;
  ruleValue: string;
  description: string;
  createdAt: string;
  createdBy: string;
  updatedAt?: string;
  updatedBy?: string;
}

export interface LaborLawRuleLookupResponse {
  rules: LaborLawRuleResponse[];
}

export interface LaborLawRuleUploadError {
  row: number;
  message: string;
}

export interface LaborLawRuleUploadResponse {
  uploadedCount: number;
  failedCount: number;
  errors: LaborLawRuleUploadError[];
}

export interface LaborLawRuleListResponse {
  content: LaborLawRuleResponse[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface LaborLawRuleFilters {
  facilityId?: number;
  region?: string;
  effectiveDateFrom?: string;
  effectiveDateTo?: string;
  page?: number;
  size?: number;
}