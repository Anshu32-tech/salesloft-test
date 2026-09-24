export interface HolidayCreateRequest {
  name: string;
  date: string;
  effective_from: string;
  effective_to?: string;
  region: string;
  facility_id: number;
}

export interface HolidayUpdateRequest {
  name: string;
  date: string;
  effective_from: string;
  effective_to?: string;
  region: string;
  facility_id: number;
}

export interface HolidayResponse {
  id: number;
  name: string;
  date: string;
  effective_from: string;
  effective_to?: string;
  region: string;
  facility_id: number;
  is_currently_effective?: boolean;
  created_at: string;
  created_by: string;
  updated_at?: string;
  updated_by?: string;
}

export interface HolidayListResponse {
  holidays: HolidayResponse[];
  total: number;
  page: number;
  page_size: number;
}

export interface UploadError {
  row?: number;
  field?: string;
  message: string;
}

export interface HolidayUploadResponse {
  uploaded_count: number;
  failed_count: number;
  errors: UploadError[];
}

export interface HolidayFilters {
  facility_id?: number;
  region?: string;
  date_from?: string;
  date_to?: string;
  effective_on?: string;
}