import apiClient from './authApi';
import {
  LaborLawRuleCreateRequest,
  LaborLawRuleUpdateRequest,
  LaborLawRuleResponse,
  LaborLawRuleLookupResponse,
  LaborLawRuleUploadResponse,
  LaborLawRuleListResponse,
  LaborLawRuleFilters,
} from '../types/laborLawRule.types';

export const createLaborLawRule = async (
  request: LaborLawRuleCreateRequest
): Promise<LaborLawRuleResponse> => {
  const response = await apiClient.post<LaborLawRuleResponse>(
    '/api/reference-data/labor-law-rules',
    request,
    { baseURL: '' }
  );
  return response.data;
};

export const updateLaborLawRule = async (
  id: number,
  request: LaborLawRuleUpdateRequest
): Promise<LaborLawRuleResponse> => {
  const response = await apiClient.put<LaborLawRuleResponse>(
    `/api/reference-data/labor-law-rules/${id}`,
    request,
    { baseURL: '' }
  );
  return response.data;
};

export const getLaborLawRules = async (
  filters: LaborLawRuleFilters = {}
): Promise<LaborLawRuleListResponse> => {
  const params = new URLSearchParams();
  
  if (filters.facilityId !== undefined) {
    params.append('facilityId', filters.facilityId.toString());
  }
  if (filters.region) {
    params.append('region', filters.region);
  }
  if (filters.effectiveDateFrom) {
    params.append('effectiveDateFrom', filters.effectiveDateFrom);
  }
  if (filters.effectiveDateTo) {
    params.append('effectiveDateTo', filters.effectiveDateTo);
  }
  if (filters.page !== undefined) {
    params.append('page', filters.page.toString());
  }
  if (filters.size !== undefined) {
    params.append('size', filters.size.toString());
  }

  const response = await apiClient.get<LaborLawRuleListResponse>(
    '/api/reference-data/labor-law-rules',
    { params, baseURL: '' }
  );
  return response.data;
};

export const lookupLaborLawRules = async (
  facilityId: number,
  region: string,
  effectiveDate: string
): Promise<LaborLawRuleLookupResponse> => {
  const response = await apiClient.get<LaborLawRuleLookupResponse>(
    '/api/reference-data/labor-law-rules/lookup',
    {
      params: {
        facilityId,
        region,
        effectiveDate,
      },
      baseURL: '',
    }
  );
  return response.data;
};

export const uploadLaborLawRules = async (
  file: File
): Promise<LaborLawRuleUploadResponse> => {
  const formData = new FormData();
  formData.append('file', file);

  const response = await apiClient.post<LaborLawRuleUploadResponse>(
    '/api/reference-data/labor-law-rules/upload',
    formData,
    {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
      baseURL: '',
    }
  );
  return response.data;
};