--
-- PostgreSQL database dump
--

\restrict JdkkdTcSp25hZj3p6nM6t8DFcta6DyoiGShBiBgrbaOldguKaw6c7S840lheM92

-- Dumped from database version 16.14
-- Dumped by pg_dump version 16.14

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: assignments; Type: TABLE; Schema: public; Owner: vis_user
--

CREATE TABLE public.assignments (
    id bigint NOT NULL,
    roster_id bigint NOT NULL,
    staff_id bigint NOT NULL,
    shift_date date,
    shift_start_time time without time zone,
    shift_end_time time without time zone,
    shift_type character varying(50)
);


ALTER TABLE public.assignments OWNER TO vis_user;

--
-- Name: assignments_id_seq; Type: SEQUENCE; Schema: public; Owner: vis_user
--

CREATE SEQUENCE public.assignments_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.assignments_id_seq OWNER TO vis_user;

--
-- Name: assignments_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: vis_user
--

ALTER SEQUENCE public.assignments_id_seq OWNED BY public.assignments.id;


--
-- Name: audit_events; Type: TABLE; Schema: public; Owner: vis_user
--

CREATE TABLE public.audit_events (
    id bigint NOT NULL,
    entity_type character varying(50) NOT NULL,
    entity_id bigint,
    action character varying(50),
    action_type character varying(50),
    actor character varying(255),
    actor_id character varying(255),
    actor_user_id bigint,
    facility_context bigint,
    "timestamp" timestamp without time zone DEFAULT now() NOT NULL,
    changes jsonb,
    metadata jsonb,
    before_summary text,
    after_summary text,
    context_facility_id bigint,
    context_roster_week character varying(50),
    context_correlation_id character varying(100),
    result_status character varying(20) DEFAULT 'SUCCESS'::character varying
);


ALTER TABLE public.audit_events OWNER TO vis_user;

--
-- Name: audit_events_id_seq; Type: SEQUENCE; Schema: public; Owner: vis_user
--

CREATE SEQUENCE public.audit_events_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.audit_events_id_seq OWNER TO vis_user;

--
-- Name: audit_events_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: vis_user
--

ALTER SEQUENCE public.audit_events_id_seq OWNED BY public.audit_events.id;


--
-- Name: compliance_check_result; Type: TABLE; Schema: public; Owner: vis_user
--

CREATE TABLE public.compliance_check_result (
    id bigint NOT NULL,
    roster_id bigint NOT NULL,
    facility_id bigint NOT NULL,
    status character varying(50) NOT NULL,
    summary text,
    "timestamp" timestamp without time zone DEFAULT now() NOT NULL,
    created_at timestamp without time zone DEFAULT now()
);


ALTER TABLE public.compliance_check_result OWNER TO vis_user;

--
-- Name: compliance_check_result_id_seq; Type: SEQUENCE; Schema: public; Owner: vis_user
--

CREATE SEQUENCE public.compliance_check_result_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.compliance_check_result_id_seq OWNER TO vis_user;

--
-- Name: compliance_check_result_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: vis_user
--

ALTER SEQUENCE public.compliance_check_result_id_seq OWNED BY public.compliance_check_result.id;


--
-- Name: compliance_violation_detail; Type: TABLE; Schema: public; Owner: vis_user
--

CREATE TABLE public.compliance_violation_detail (
    id bigint NOT NULL,
    check_result_id bigint NOT NULL,
    severity character varying(20) NOT NULL,
    rule_reference character varying(255),
    description text NOT NULL,
    affected_assignment_ids text,
    "timestamp" timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE public.compliance_violation_detail OWNER TO vis_user;

--
-- Name: compliance_violation_detail_id_seq; Type: SEQUENCE; Schema: public; Owner: vis_user
--

CREATE SEQUENCE public.compliance_violation_detail_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.compliance_violation_detail_id_seq OWNER TO vis_user;

--
-- Name: compliance_violation_detail_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: vis_user
--

ALTER SEQUENCE public.compliance_violation_detail_id_seq OWNED BY public.compliance_violation_detail.id;


--
-- Name: export_events; Type: TABLE; Schema: public; Owner: vis_user
--

CREATE TABLE public.export_events (
    id bigint NOT NULL,
    roster_id bigint NOT NULL,
    actor_id character varying(255) NOT NULL,
    export_timestamp timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    file_size_bytes bigint,
    row_count integer,
    status character varying(50) NOT NULL,
    error_message text
);


ALTER TABLE public.export_events OWNER TO vis_user;

--
-- Name: export_events_id_seq; Type: SEQUENCE; Schema: public; Owner: vis_user
--

CREATE SEQUENCE public.export_events_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.export_events_id_seq OWNER TO vis_user;

--
-- Name: export_events_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: vis_user
--

ALTER SEQUENCE public.export_events_id_seq OWNED BY public.export_events.id;


--
-- Name: facility_user_scopes; Type: TABLE; Schema: public; Owner: vis_user
--

CREATE TABLE public.facility_user_scopes (
    id bigint NOT NULL,
    user_id bigint NOT NULL,
    facility_id bigint NOT NULL,
    facility_name character varying(200) NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE public.facility_user_scopes OWNER TO vis_user;

--
-- Name: facility_user_scopes_id_seq; Type: SEQUENCE; Schema: public; Owner: vis_user
--

CREATE SEQUENCE public.facility_user_scopes_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.facility_user_scopes_id_seq OWNER TO vis_user;

--
-- Name: facility_user_scopes_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: vis_user
--

ALTER SEQUENCE public.facility_user_scopes_id_seq OWNED BY public.facility_user_scopes.id;


--
-- Name: flyway_schema_history; Type: TABLE; Schema: public; Owner: vis_user
--

CREATE TABLE public.flyway_schema_history (
    installed_rank integer NOT NULL,
    version character varying(50),
    description character varying(200) NOT NULL,
    type character varying(20) NOT NULL,
    script character varying(1000) NOT NULL,
    checksum integer,
    installed_by character varying(100) NOT NULL,
    installed_on timestamp without time zone DEFAULT now() NOT NULL,
    execution_time integer NOT NULL,
    success boolean NOT NULL
);


ALTER TABLE public.flyway_schema_history OWNER TO vis_user;

--
-- Name: holiday_calendar; Type: TABLE; Schema: public; Owner: vis_user
--

CREATE TABLE public.holiday_calendar (
    id bigint NOT NULL,
    facility_id bigint NOT NULL,
    date date NOT NULL,
    name character varying(255) NOT NULL
);


ALTER TABLE public.holiday_calendar OWNER TO vis_user;

--
-- Name: holiday_calendar_id_seq; Type: SEQUENCE; Schema: public; Owner: vis_user
--

CREATE SEQUENCE public.holiday_calendar_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.holiday_calendar_id_seq OWNER TO vis_user;

--
-- Name: holiday_calendar_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: vis_user
--

ALTER SEQUENCE public.holiday_calendar_id_seq OWNED BY public.holiday_calendar.id;


--
-- Name: holiday_entries; Type: TABLE; Schema: public; Owner: vis_user
--

CREATE TABLE public.holiday_entries (
    id bigint NOT NULL,
    name character varying(255) NOT NULL,
    date date NOT NULL,
    effective_from date NOT NULL,
    effective_to date,
    region character varying(100) NOT NULL,
    facility_id bigint NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    created_by character varying(255) NOT NULL,
    updated_at timestamp without time zone,
    updated_by character varying(255),
    CONSTRAINT chk_effective_dates CHECK (((effective_to IS NULL) OR (effective_to >= effective_from)))
);


ALTER TABLE public.holiday_entries OWNER TO vis_user;

--
-- Name: holiday_entries_id_seq; Type: SEQUENCE; Schema: public; Owner: vis_user
--

CREATE SEQUENCE public.holiday_entries_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.holiday_entries_id_seq OWNER TO vis_user;

--
-- Name: holiday_entries_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: vis_user
--

ALTER SEQUENCE public.holiday_entries_id_seq OWNED BY public.holiday_entries.id;


--
-- Name: holiday_entry; Type: TABLE; Schema: public; Owner: vis_user
--

CREATE TABLE public.holiday_entry (
    id bigint NOT NULL,
    facility_id bigint,
    region character varying(100),
    holiday_date date NOT NULL,
    holiday_name character varying(255) NOT NULL,
    holiday_type character varying(50),
    created_at timestamp without time zone
);


ALTER TABLE public.holiday_entry OWNER TO vis_user;

--
-- Name: holiday_entry_id_seq; Type: SEQUENCE; Schema: public; Owner: vis_user
--

CREATE SEQUENCE public.holiday_entry_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.holiday_entry_id_seq OWNER TO vis_user;

--
-- Name: holiday_entry_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: vis_user
--

ALTER SEQUENCE public.holiday_entry_id_seq OWNED BY public.holiday_entry.id;


--
-- Name: labor_law_rule; Type: TABLE; Schema: public; Owner: vis_user
--

CREATE TABLE public.labor_law_rule (
    id bigint NOT NULL,
    facility_id bigint,
    region character varying(100),
    rule_code character varying(100) NOT NULL,
    rule_description text NOT NULL,
    effective_date date NOT NULL,
    end_date date,
    rule_parameters text,
    created_at timestamp without time zone
);


ALTER TABLE public.labor_law_rule OWNER TO vis_user;

--
-- Name: labor_law_rule_id_seq; Type: SEQUENCE; Schema: public; Owner: vis_user
--

CREATE SEQUENCE public.labor_law_rule_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.labor_law_rule_id_seq OWNER TO vis_user;

--
-- Name: labor_law_rule_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: vis_user
--

ALTER SEQUENCE public.labor_law_rule_id_seq OWNED BY public.labor_law_rule.id;


--
-- Name: labor_law_rules; Type: TABLE; Schema: public; Owner: vis_user
--

CREATE TABLE public.labor_law_rules (
    id bigint NOT NULL,
    facility_id bigint NOT NULL,
    region character varying(100) NOT NULL,
    effective_date date NOT NULL,
    rule_type character varying(100) NOT NULL,
    rule_value text NOT NULL,
    description text,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by character varying(255) NOT NULL,
    updated_at timestamp without time zone,
    updated_by character varying(255)
);


ALTER TABLE public.labor_law_rules OWNER TO vis_user;

--
-- Name: labor_law_rules_id_seq; Type: SEQUENCE; Schema: public; Owner: vis_user
--

CREATE SEQUENCE public.labor_law_rules_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.labor_law_rules_id_seq OWNER TO vis_user;

--
-- Name: labor_law_rules_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: vis_user
--

ALTER SEQUENCE public.labor_law_rules_id_seq OWNED BY public.labor_law_rules.id;


--
-- Name: request_decision_history; Type: TABLE; Schema: public; Owner: vis_user
--

CREATE TABLE public.request_decision_history (
    id bigint NOT NULL,
    shift_change_request_id bigint NOT NULL,
    decision character varying(50) NOT NULL,
    decided_by bigint,
    decided_at timestamp without time zone DEFAULT now() NOT NULL,
    notes text
);


ALTER TABLE public.request_decision_history OWNER TO vis_user;

--
-- Name: request_decision_history_id_seq; Type: SEQUENCE; Schema: public; Owner: vis_user
--

CREATE SEQUENCE public.request_decision_history_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.request_decision_history_id_seq OWNER TO vis_user;

--
-- Name: request_decision_history_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: vis_user
--

ALTER SEQUENCE public.request_decision_history_id_seq OWNED BY public.request_decision_history.id;


--
-- Name: role_mappings; Type: TABLE; Schema: public; Owner: vis_user
--

CREATE TABLE public.role_mappings (
    id bigint NOT NULL,
    user_id bigint NOT NULL,
    role character varying(50) NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT chk_role CHECK (((role)::text = ANY ((ARRAY['FACILITY_MANAGER'::character varying, 'GROUND_STAFF'::character varying])::text[])))
);


ALTER TABLE public.role_mappings OWNER TO vis_user;

--
-- Name: role_mappings_id_seq; Type: SEQUENCE; Schema: public; Owner: vis_user
--

CREATE SEQUENCE public.role_mappings_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.role_mappings_id_seq OWNER TO vis_user;

--
-- Name: role_mappings_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: vis_user
--

ALTER SEQUENCE public.role_mappings_id_seq OWNED BY public.role_mappings.id;


--
-- Name: roster_ai_suggestions; Type: TABLE; Schema: public; Owner: vis_user
--

CREATE TABLE public.roster_ai_suggestions (
    id bigint NOT NULL,
    roster_id bigint NOT NULL,
    suggestion_text text NOT NULL,
    category character varying(100),
    created_at timestamp without time zone DEFAULT now(),
    affected_staff_ids bigint[],
    suggestion_type character varying(100),
    message text
);


ALTER TABLE public.roster_ai_suggestions OWNER TO vis_user;

--
-- Name: roster_ai_suggestions_id_seq; Type: SEQUENCE; Schema: public; Owner: vis_user
--

CREATE SEQUENCE public.roster_ai_suggestions_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.roster_ai_suggestions_id_seq OWNER TO vis_user;

--
-- Name: roster_ai_suggestions_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: vis_user
--

ALTER SEQUENCE public.roster_ai_suggestions_id_seq OWNED BY public.roster_ai_suggestions.id;


--
-- Name: roster_assignments; Type: TABLE; Schema: public; Owner: vis_user
--

CREATE TABLE public.roster_assignments (
    id bigint NOT NULL,
    roster_id bigint NOT NULL,
    staff_id bigint NOT NULL,
    shift_type character varying(50) NOT NULL,
    assignment_date date NOT NULL,
    start_time time without time zone NOT NULL,
    end_time time without time zone NOT NULL,
    created_at timestamp without time zone DEFAULT now()
);


ALTER TABLE public.roster_assignments OWNER TO vis_user;

--
-- Name: roster_assignments_id_seq; Type: SEQUENCE; Schema: public; Owner: vis_user
--

CREATE SEQUENCE public.roster_assignments_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.roster_assignments_id_seq OWNER TO vis_user;

--
-- Name: roster_assignments_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: vis_user
--

ALTER SEQUENCE public.roster_assignments_id_seq OWNED BY public.roster_assignments.id;


--
-- Name: roster_compliance_issues; Type: TABLE; Schema: public; Owner: vis_user
--

CREATE TABLE public.roster_compliance_issues (
    id bigint NOT NULL,
    roster_id bigint NOT NULL,
    severity character varying(50) NOT NULL,
    description text NOT NULL,
    rule_type character varying(100),
    created_at timestamp without time zone DEFAULT now()
);


ALTER TABLE public.roster_compliance_issues OWNER TO vis_user;

--
-- Name: roster_compliance_issues_id_seq; Type: SEQUENCE; Schema: public; Owner: vis_user
--

CREATE SEQUENCE public.roster_compliance_issues_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.roster_compliance_issues_id_seq OWNER TO vis_user;

--
-- Name: roster_compliance_issues_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: vis_user
--

ALTER SEQUENCE public.roster_compliance_issues_id_seq OWNED BY public.roster_compliance_issues.id;


--
-- Name: roster_holiday_warnings; Type: TABLE; Schema: public; Owner: vis_user
--

CREATE TABLE public.roster_holiday_warnings (
    id bigint NOT NULL,
    roster_id bigint NOT NULL,
    holiday_name character varying(255) NOT NULL,
    holiday_date date NOT NULL,
    warning_text text,
    created_at timestamp without time zone DEFAULT now()
);


ALTER TABLE public.roster_holiday_warnings OWNER TO vis_user;

--
-- Name: roster_holiday_warnings_id_seq; Type: SEQUENCE; Schema: public; Owner: vis_user
--

CREATE SEQUENCE public.roster_holiday_warnings_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.roster_holiday_warnings_id_seq OWNER TO vis_user;

--
-- Name: roster_holiday_warnings_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: vis_user
--

ALTER SEQUENCE public.roster_holiday_warnings_id_seq OWNED BY public.roster_holiday_warnings.id;


--
-- Name: roster_shifts; Type: TABLE; Schema: public; Owner: vis_user
--

CREATE TABLE public.roster_shifts (
    id bigint NOT NULL,
    roster_id bigint NOT NULL,
    staff_id bigint NOT NULL,
    start_time timestamp without time zone NOT NULL,
    end_time timestamp without time zone NOT NULL,
    shift_type character varying(50) NOT NULL,
    is_holiday boolean DEFAULT false,
    is_manual_override boolean DEFAULT false
);


ALTER TABLE public.roster_shifts OWNER TO vis_user;

--
-- Name: roster_shifts_id_seq; Type: SEQUENCE; Schema: public; Owner: vis_user
--

CREATE SEQUENCE public.roster_shifts_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.roster_shifts_id_seq OWNER TO vis_user;

--
-- Name: roster_shifts_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: vis_user
--

ALTER SEQUENCE public.roster_shifts_id_seq OWNED BY public.roster_shifts.id;


--
-- Name: roster_status_history; Type: TABLE; Schema: public; Owner: vis_user
--

CREATE TABLE public.roster_status_history (
    history_id bigint NOT NULL,
    roster_id bigint NOT NULL,
    status character varying(50) NOT NULL,
    changed_at timestamp without time zone DEFAULT now() NOT NULL,
    changed_by bigint NOT NULL
);


ALTER TABLE public.roster_status_history OWNER TO vis_user;

--
-- Name: roster_status_history_history_id_seq; Type: SEQUENCE; Schema: public; Owner: vis_user
--

CREATE SEQUENCE public.roster_status_history_history_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.roster_status_history_history_id_seq OWNER TO vis_user;

--
-- Name: roster_status_history_history_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: vis_user
--

ALTER SEQUENCE public.roster_status_history_history_id_seq OWNED BY public.roster_status_history.history_id;


--
-- Name: rosters; Type: TABLE; Schema: public; Owner: vis_user
--

CREATE TABLE public.rosters (
    id bigint NOT NULL,
    facility_id bigint NOT NULL,
    week_start_date date NOT NULL,
    status character varying(50) DEFAULT 'DRAFT'::character varying NOT NULL,
    created_at timestamp without time zone DEFAULT now(),
    updated_at timestamp without time zone DEFAULT now(),
    generated_at timestamp without time zone,
    generated_by bigint,
    langgraph_request_payload jsonb,
    langgraph_response_payload jsonb
);


ALTER TABLE public.rosters OWNER TO vis_user;

--
-- Name: rosters_id_seq; Type: SEQUENCE; Schema: public; Owner: vis_user
--

CREATE SEQUENCE public.rosters_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.rosters_id_seq OWNER TO vis_user;

--
-- Name: rosters_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: vis_user
--

ALTER SEQUENCE public.rosters_id_seq OWNED BY public.rosters.id;


--
-- Name: schedule; Type: TABLE; Schema: public; Owner: vis_user
--

CREATE TABLE public.schedule (
    schedule_id bigint NOT NULL,
    user_id bigint NOT NULL,
    shift_date date NOT NULL,
    start_time time without time zone NOT NULL,
    end_time time without time zone NOT NULL,
    facility_id bigint
);


ALTER TABLE public.schedule OWNER TO vis_user;

--
-- Name: schedule_schedule_id_seq; Type: SEQUENCE; Schema: public; Owner: vis_user
--

CREATE SEQUENCE public.schedule_schedule_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.schedule_schedule_id_seq OWNER TO vis_user;

--
-- Name: schedule_schedule_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: vis_user
--

ALTER SEQUENCE public.schedule_schedule_id_seq OWNED BY public.schedule.schedule_id;


--
-- Name: shift_assignments; Type: TABLE; Schema: public; Owner: vis_user
--

CREATE TABLE public.shift_assignments (
    id bigint NOT NULL,
    weekly_roster_id bigint,
    facility_id bigint NOT NULL,
    staff_id bigint NOT NULL,
    start_time timestamp without time zone NOT NULL,
    end_time timestamp without time zone NOT NULL,
    shift_type character varying(50) DEFAULT 'DAY'::character varying NOT NULL,
    status character varying(50) DEFAULT 'SCHEDULED'::character varying NOT NULL,
    created_at timestamp without time zone DEFAULT now(),
    updated_at timestamp without time zone DEFAULT now(),
    created_by bigint,
    updated_by bigint
);


ALTER TABLE public.shift_assignments OWNER TO vis_user;

--
-- Name: shift_assignments_id_seq; Type: SEQUENCE; Schema: public; Owner: vis_user
--

CREATE SEQUENCE public.shift_assignments_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.shift_assignments_id_seq OWNER TO vis_user;

--
-- Name: shift_assignments_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: vis_user
--

ALTER SEQUENCE public.shift_assignments_id_seq OWNED BY public.shift_assignments.id;


--
-- Name: shift_change_request; Type: TABLE; Schema: public; Owner: vis_user
--

CREATE TABLE public.shift_change_request (
    id bigint NOT NULL,
    shift_id bigint NOT NULL,
    staff_id bigint NOT NULL,
    reason text NOT NULL,
    requested_change_details text,
    status character varying(50) NOT NULL,
    submitted_at timestamp without time zone NOT NULL,
    reviewed_at timestamp without time zone,
    reviewed_by bigint,
    approved_by_manager_id bigint,
    rejected_by_manager_id bigint,
    decision_notes text,
    approved_at timestamp without time zone,
    rejected_at timestamp without time zone
);


ALTER TABLE public.shift_change_request OWNER TO vis_user;

--
-- Name: shift_change_request_id_seq; Type: SEQUENCE; Schema: public; Owner: vis_user
--

CREATE SEQUENCE public.shift_change_request_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.shift_change_request_id_seq OWNER TO vis_user;

--
-- Name: shift_change_request_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: vis_user
--

ALTER SEQUENCE public.shift_change_request_id_seq OWNED BY public.shift_change_request.id;


--
-- Name: shift_change_requests; Type: TABLE; Schema: public; Owner: vis_user
--

CREATE TABLE public.shift_change_requests (
    id bigint NOT NULL,
    shift_id bigint NOT NULL,
    staff_id bigint NOT NULL,
    request_type character varying(50) NOT NULL,
    reason text,
    status character varying(50) DEFAULT 'PENDING'::character varying NOT NULL,
    target_staff_id bigint,
    decision_by bigint,
    decision_reason text,
    decision_at timestamp without time zone,
    created_at timestamp without time zone DEFAULT now(),
    updated_at timestamp without time zone DEFAULT now()
);


ALTER TABLE public.shift_change_requests OWNER TO vis_user;

--
-- Name: shift_change_requests_id_seq; Type: SEQUENCE; Schema: public; Owner: vis_user
--

CREATE SEQUENCE public.shift_change_requests_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.shift_change_requests_id_seq OWNER TO vis_user;

--
-- Name: shift_change_requests_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: vis_user
--

ALTER SEQUENCE public.shift_change_requests_id_seq OWNED BY public.shift_change_requests.id;


--
-- Name: shift_request; Type: TABLE; Schema: public; Owner: vis_user
--

CREATE TABLE public.shift_request (
    request_id bigint NOT NULL,
    user_id bigint NOT NULL,
    request_type character varying(255) NOT NULL,
    requested_date date NOT NULL,
    status character varying(255) NOT NULL,
    created_at timestamp without time zone NOT NULL,
    facility_id bigint,
    reason character varying(255)
);


ALTER TABLE public.shift_request OWNER TO vis_user;

--
-- Name: shift_request_request_id_seq; Type: SEQUENCE; Schema: public; Owner: vis_user
--

CREATE SEQUENCE public.shift_request_request_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.shift_request_request_id_seq OWNER TO vis_user;

--
-- Name: shift_request_request_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: vis_user
--

ALTER SEQUENCE public.shift_request_request_id_seq OWNED BY public.shift_request.request_id;


--
-- Name: shift_template_skills; Type: TABLE; Schema: public; Owner: vis_user
--

CREATE TABLE public.shift_template_skills (
    shift_template_id bigint NOT NULL,
    skill character varying(100) NOT NULL
);


ALTER TABLE public.shift_template_skills OWNER TO vis_user;

--
-- Name: shift_templates; Type: TABLE; Schema: public; Owner: vis_user
--

CREATE TABLE public.shift_templates (
    id bigint NOT NULL,
    facility_id bigint NOT NULL,
    name character varying(255) NOT NULL,
    start_time time without time zone NOT NULL,
    end_time time without time zone NOT NULL,
    required_role character varying(100)
);


ALTER TABLE public.shift_templates OWNER TO vis_user;

--
-- Name: shift_templates_id_seq; Type: SEQUENCE; Schema: public; Owner: vis_user
--

CREATE SEQUENCE public.shift_templates_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.shift_templates_id_seq OWNER TO vis_user;

--
-- Name: shift_templates_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: vis_user
--

ALTER SEQUENCE public.shift_templates_id_seq OWNED BY public.shift_templates.id;


--
-- Name: staff; Type: TABLE; Schema: public; Owner: vis_user
--

CREATE TABLE public.staff (
    id bigint NOT NULL,
    name character varying(255) NOT NULL,
    contact character varying(255) NOT NULL,
    role character varying(100) NOT NULL,
    employment_status character varying(50) NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    deleted_at timestamp without time zone,
    status character varying(50) DEFAULT 'ACTIVE'::character varying,
    facility_id bigint DEFAULT 100,
    email character varying(255),
    phone character varying(50)
);


ALTER TABLE public.staff OWNER TO vis_user;

--
-- Name: staff_id_seq; Type: SEQUENCE; Schema: public; Owner: vis_user
--

CREATE SEQUENCE public.staff_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.staff_id_seq OWNER TO vis_user;

--
-- Name: staff_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: vis_user
--

ALTER SEQUENCE public.staff_id_seq OWNED BY public.staff.id;


--
-- Name: staff_members; Type: TABLE; Schema: public; Owner: vis_user
--

CREATE TABLE public.staff_members (
    id bigint NOT NULL,
    facility_id bigint NOT NULL,
    name character varying(255) NOT NULL,
    role character varying(255) NOT NULL,
    availability jsonb,
    contract_hours double precision,
    employment_status character varying(255) NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    contact character varying(255) NOT NULL,
    version bigint
);


ALTER TABLE public.staff_members OWNER TO vis_user;

--
-- Name: staff_members_id_seq; Type: SEQUENCE; Schema: public; Owner: vis_user
--

CREATE SEQUENCE public.staff_members_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.staff_members_id_seq OWNER TO vis_user;

--
-- Name: staff_members_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: vis_user
--

ALTER SEQUENCE public.staff_members_id_seq OWNED BY public.staff_members.id;


--
-- Name: staff_skills; Type: TABLE; Schema: public; Owner: vis_user
--

CREATE TABLE public.staff_skills (
    staff_id bigint NOT NULL,
    skill character varying(255) NOT NULL
);


ALTER TABLE public.staff_skills OWNER TO vis_user;

--
-- Name: users; Type: TABLE; Schema: public; Owner: vis_user
--

CREATE TABLE public.users (
    id bigint NOT NULL,
    username character varying(100) NOT NULL,
    password_hash character varying(255) NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    staff_id bigint
);


ALTER TABLE public.users OWNER TO vis_user;

--
-- Name: users_id_seq; Type: SEQUENCE; Schema: public; Owner: vis_user
--

CREATE SEQUENCE public.users_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.users_id_seq OWNER TO vis_user;

--
-- Name: users_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: vis_user
--

ALTER SEQUENCE public.users_id_seq OWNED BY public.users.id;


--
-- Name: weekly_rosters; Type: TABLE; Schema: public; Owner: vis_user
--

CREATE TABLE public.weekly_rosters (
    id bigint NOT NULL,
    facility_id bigint NOT NULL,
    week_start_date date NOT NULL,
    week_end_date date NOT NULL,
    status character varying(50) DEFAULT 'DRAFT'::character varying NOT NULL,
    generated_at timestamp without time zone DEFAULT now(),
    generated_by bigint,
    published_at timestamp without time zone,
    published_by bigint,
    created_at timestamp without time zone DEFAULT now(),
    updated_at timestamp without time zone DEFAULT now(),
    version bigint DEFAULT 1
);


ALTER TABLE public.weekly_rosters OWNER TO vis_user;

--
-- Name: weekly_rosters_id_seq; Type: SEQUENCE; Schema: public; Owner: vis_user
--

CREATE SEQUENCE public.weekly_rosters_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.weekly_rosters_id_seq OWNER TO vis_user;

--
-- Name: weekly_rosters_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: vis_user
--

ALTER SEQUENCE public.weekly_rosters_id_seq OWNED BY public.weekly_rosters.id;


--
-- Name: assignments id; Type: DEFAULT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.assignments ALTER COLUMN id SET DEFAULT nextval('public.assignments_id_seq'::regclass);


--
-- Name: audit_events id; Type: DEFAULT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.audit_events ALTER COLUMN id SET DEFAULT nextval('public.audit_events_id_seq'::regclass);


--
-- Name: compliance_check_result id; Type: DEFAULT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.compliance_check_result ALTER COLUMN id SET DEFAULT nextval('public.compliance_check_result_id_seq'::regclass);


--
-- Name: compliance_violation_detail id; Type: DEFAULT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.compliance_violation_detail ALTER COLUMN id SET DEFAULT nextval('public.compliance_violation_detail_id_seq'::regclass);


--
-- Name: export_events id; Type: DEFAULT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.export_events ALTER COLUMN id SET DEFAULT nextval('public.export_events_id_seq'::regclass);


--
-- Name: facility_user_scopes id; Type: DEFAULT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.facility_user_scopes ALTER COLUMN id SET DEFAULT nextval('public.facility_user_scopes_id_seq'::regclass);


--
-- Name: holiday_calendar id; Type: DEFAULT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.holiday_calendar ALTER COLUMN id SET DEFAULT nextval('public.holiday_calendar_id_seq'::regclass);


--
-- Name: holiday_entries id; Type: DEFAULT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.holiday_entries ALTER COLUMN id SET DEFAULT nextval('public.holiday_entries_id_seq'::regclass);


--
-- Name: holiday_entry id; Type: DEFAULT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.holiday_entry ALTER COLUMN id SET DEFAULT nextval('public.holiday_entry_id_seq'::regclass);


--
-- Name: labor_law_rule id; Type: DEFAULT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.labor_law_rule ALTER COLUMN id SET DEFAULT nextval('public.labor_law_rule_id_seq'::regclass);


--
-- Name: labor_law_rules id; Type: DEFAULT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.labor_law_rules ALTER COLUMN id SET DEFAULT nextval('public.labor_law_rules_id_seq'::regclass);


--
-- Name: request_decision_history id; Type: DEFAULT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.request_decision_history ALTER COLUMN id SET DEFAULT nextval('public.request_decision_history_id_seq'::regclass);


--
-- Name: role_mappings id; Type: DEFAULT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.role_mappings ALTER COLUMN id SET DEFAULT nextval('public.role_mappings_id_seq'::regclass);


--
-- Name: roster_ai_suggestions id; Type: DEFAULT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.roster_ai_suggestions ALTER COLUMN id SET DEFAULT nextval('public.roster_ai_suggestions_id_seq'::regclass);


--
-- Name: roster_assignments id; Type: DEFAULT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.roster_assignments ALTER COLUMN id SET DEFAULT nextval('public.roster_assignments_id_seq'::regclass);


--
-- Name: roster_compliance_issues id; Type: DEFAULT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.roster_compliance_issues ALTER COLUMN id SET DEFAULT nextval('public.roster_compliance_issues_id_seq'::regclass);


--
-- Name: roster_holiday_warnings id; Type: DEFAULT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.roster_holiday_warnings ALTER COLUMN id SET DEFAULT nextval('public.roster_holiday_warnings_id_seq'::regclass);


--
-- Name: roster_shifts id; Type: DEFAULT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.roster_shifts ALTER COLUMN id SET DEFAULT nextval('public.roster_shifts_id_seq'::regclass);


--
-- Name: roster_status_history history_id; Type: DEFAULT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.roster_status_history ALTER COLUMN history_id SET DEFAULT nextval('public.roster_status_history_history_id_seq'::regclass);


--
-- Name: rosters id; Type: DEFAULT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.rosters ALTER COLUMN id SET DEFAULT nextval('public.rosters_id_seq'::regclass);


--
-- Name: schedule schedule_id; Type: DEFAULT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.schedule ALTER COLUMN schedule_id SET DEFAULT nextval('public.schedule_schedule_id_seq'::regclass);


--
-- Name: shift_assignments id; Type: DEFAULT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.shift_assignments ALTER COLUMN id SET DEFAULT nextval('public.shift_assignments_id_seq'::regclass);


--
-- Name: shift_change_request id; Type: DEFAULT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.shift_change_request ALTER COLUMN id SET DEFAULT nextval('public.shift_change_request_id_seq'::regclass);


--
-- Name: shift_change_requests id; Type: DEFAULT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.shift_change_requests ALTER COLUMN id SET DEFAULT nextval('public.shift_change_requests_id_seq'::regclass);


--
-- Name: shift_request request_id; Type: DEFAULT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.shift_request ALTER COLUMN request_id SET DEFAULT nextval('public.shift_request_request_id_seq'::regclass);


--
-- Name: shift_templates id; Type: DEFAULT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.shift_templates ALTER COLUMN id SET DEFAULT nextval('public.shift_templates_id_seq'::regclass);


--
-- Name: staff id; Type: DEFAULT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.staff ALTER COLUMN id SET DEFAULT nextval('public.staff_id_seq'::regclass);


--
-- Name: staff_members id; Type: DEFAULT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.staff_members ALTER COLUMN id SET DEFAULT nextval('public.staff_members_id_seq'::regclass);


--
-- Name: users id; Type: DEFAULT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.users ALTER COLUMN id SET DEFAULT nextval('public.users_id_seq'::regclass);


--
-- Name: weekly_rosters id; Type: DEFAULT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.weekly_rosters ALTER COLUMN id SET DEFAULT nextval('public.weekly_rosters_id_seq'::regclass);


--
-- Name: assignments assignments_pkey; Type: CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.assignments
    ADD CONSTRAINT assignments_pkey PRIMARY KEY (id);


--
-- Name: audit_events audit_events_pkey; Type: CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.audit_events
    ADD CONSTRAINT audit_events_pkey PRIMARY KEY (id);


--
-- Name: compliance_check_result compliance_check_result_pkey; Type: CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.compliance_check_result
    ADD CONSTRAINT compliance_check_result_pkey PRIMARY KEY (id);


--
-- Name: compliance_violation_detail compliance_violation_detail_pkey; Type: CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.compliance_violation_detail
    ADD CONSTRAINT compliance_violation_detail_pkey PRIMARY KEY (id);


--
-- Name: export_events export_events_pkey; Type: CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.export_events
    ADD CONSTRAINT export_events_pkey PRIMARY KEY (id);


--
-- Name: facility_user_scopes facility_user_scopes_pkey; Type: CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.facility_user_scopes
    ADD CONSTRAINT facility_user_scopes_pkey PRIMARY KEY (id);


--
-- Name: flyway_schema_history flyway_schema_history_pk; Type: CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.flyway_schema_history
    ADD CONSTRAINT flyway_schema_history_pk PRIMARY KEY (installed_rank);


--
-- Name: holiday_calendar holiday_calendar_pkey; Type: CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.holiday_calendar
    ADD CONSTRAINT holiday_calendar_pkey PRIMARY KEY (id);


--
-- Name: holiday_entries holiday_entries_pkey; Type: CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.holiday_entries
    ADD CONSTRAINT holiday_entries_pkey PRIMARY KEY (id);


--
-- Name: holiday_entry holiday_entry_pkey; Type: CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.holiday_entry
    ADD CONSTRAINT holiday_entry_pkey PRIMARY KEY (id);


--
-- Name: labor_law_rule labor_law_rule_pkey; Type: CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.labor_law_rule
    ADD CONSTRAINT labor_law_rule_pkey PRIMARY KEY (id);


--
-- Name: labor_law_rules labor_law_rules_pkey; Type: CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.labor_law_rules
    ADD CONSTRAINT labor_law_rules_pkey PRIMARY KEY (id);


--
-- Name: request_decision_history request_decision_history_pkey; Type: CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.request_decision_history
    ADD CONSTRAINT request_decision_history_pkey PRIMARY KEY (id);


--
-- Name: role_mappings role_mappings_pkey; Type: CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.role_mappings
    ADD CONSTRAINT role_mappings_pkey PRIMARY KEY (id);


--
-- Name: roster_ai_suggestions roster_ai_suggestions_pkey; Type: CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.roster_ai_suggestions
    ADD CONSTRAINT roster_ai_suggestions_pkey PRIMARY KEY (id);


--
-- Name: roster_assignments roster_assignments_pkey; Type: CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.roster_assignments
    ADD CONSTRAINT roster_assignments_pkey PRIMARY KEY (id);


--
-- Name: roster_compliance_issues roster_compliance_issues_pkey; Type: CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.roster_compliance_issues
    ADD CONSTRAINT roster_compliance_issues_pkey PRIMARY KEY (id);


--
-- Name: roster_holiday_warnings roster_holiday_warnings_pkey; Type: CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.roster_holiday_warnings
    ADD CONSTRAINT roster_holiday_warnings_pkey PRIMARY KEY (id);


--
-- Name: roster_shifts roster_shifts_pkey; Type: CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.roster_shifts
    ADD CONSTRAINT roster_shifts_pkey PRIMARY KEY (id);


--
-- Name: roster_status_history roster_status_history_pkey; Type: CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.roster_status_history
    ADD CONSTRAINT roster_status_history_pkey PRIMARY KEY (history_id);


--
-- Name: rosters rosters_pkey; Type: CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.rosters
    ADD CONSTRAINT rosters_pkey PRIMARY KEY (id);


--
-- Name: schedule schedule_pkey; Type: CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.schedule
    ADD CONSTRAINT schedule_pkey PRIMARY KEY (schedule_id);


--
-- Name: shift_assignments shift_assignments_pkey; Type: CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.shift_assignments
    ADD CONSTRAINT shift_assignments_pkey PRIMARY KEY (id);


--
-- Name: shift_change_request shift_change_request_pkey; Type: CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.shift_change_request
    ADD CONSTRAINT shift_change_request_pkey PRIMARY KEY (id);


--
-- Name: shift_change_requests shift_change_requests_pkey; Type: CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.shift_change_requests
    ADD CONSTRAINT shift_change_requests_pkey PRIMARY KEY (id);


--
-- Name: shift_request shift_request_pkey; Type: CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.shift_request
    ADD CONSTRAINT shift_request_pkey PRIMARY KEY (request_id);


--
-- Name: shift_templates shift_templates_pkey; Type: CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.shift_templates
    ADD CONSTRAINT shift_templates_pkey PRIMARY KEY (id);


--
-- Name: staff_members staff_members_pkey; Type: CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.staff_members
    ADD CONSTRAINT staff_members_pkey PRIMARY KEY (id);


--
-- Name: staff staff_pkey; Type: CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.staff
    ADD CONSTRAINT staff_pkey PRIMARY KEY (id);


--
-- Name: holiday_entries uq_holiday_entry; Type: CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.holiday_entries
    ADD CONSTRAINT uq_holiday_entry UNIQUE (facility_id, region, date, effective_from);


--
-- Name: users users_pkey; Type: CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_pkey PRIMARY KEY (id);


--
-- Name: users users_username_key; Type: CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_username_key UNIQUE (username);


--
-- Name: weekly_rosters weekly_rosters_pkey; Type: CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.weekly_rosters
    ADD CONSTRAINT weekly_rosters_pkey PRIMARY KEY (id);


--
-- Name: flyway_schema_history_s_idx; Type: INDEX; Schema: public; Owner: vis_user
--

CREATE INDEX flyway_schema_history_s_idx ON public.flyway_schema_history USING btree (success);


--
-- Name: idx_audit_entity; Type: INDEX; Schema: public; Owner: vis_user
--

CREATE INDEX idx_audit_entity ON public.audit_events USING btree (entity_type, entity_id);


--
-- Name: idx_audit_timestamp; Type: INDEX; Schema: public; Owner: vis_user
--

CREATE INDEX idx_audit_timestamp ON public.audit_events USING btree ("timestamp");


--
-- Name: idx_export_events_actor_id; Type: INDEX; Schema: public; Owner: vis_user
--

CREATE INDEX idx_export_events_actor_id ON public.export_events USING btree (actor_id);


--
-- Name: idx_export_events_roster_id; Type: INDEX; Schema: public; Owner: vis_user
--

CREATE INDEX idx_export_events_roster_id ON public.export_events USING btree (roster_id);


--
-- Name: idx_export_events_timestamp; Type: INDEX; Schema: public; Owner: vis_user
--

CREATE INDEX idx_export_events_timestamp ON public.export_events USING btree (export_timestamp);


--
-- Name: idx_facility_user_scopes_facility; Type: INDEX; Schema: public; Owner: vis_user
--

CREATE INDEX idx_facility_user_scopes_facility ON public.facility_user_scopes USING btree (facility_id, user_id);


--
-- Name: idx_facility_user_scopes_user_id; Type: INDEX; Schema: public; Owner: vis_user
--

CREATE INDEX idx_facility_user_scopes_user_id ON public.facility_user_scopes USING btree (user_id);


--
-- Name: idx_holiday_calendar_facility_date; Type: INDEX; Schema: public; Owner: vis_user
--

CREATE INDEX idx_holiday_calendar_facility_date ON public.holiday_calendar USING btree (facility_id, date);


--
-- Name: idx_holiday_effective_dates; Type: INDEX; Schema: public; Owner: vis_user
--

CREATE INDEX idx_holiday_effective_dates ON public.holiday_entries USING btree (effective_from, effective_to);


--
-- Name: idx_holiday_entry_facility_date; Type: INDEX; Schema: public; Owner: vis_user
--

CREATE INDEX idx_holiday_entry_facility_date ON public.holiday_entry USING btree (facility_id, holiday_date);


--
-- Name: idx_holiday_region_facility_date; Type: INDEX; Schema: public; Owner: vis_user
--

CREATE INDEX idx_holiday_region_facility_date ON public.holiday_entries USING btree (region, facility_id, date);


--
-- Name: idx_labor_law_lookup; Type: INDEX; Schema: public; Owner: vis_user
--

CREATE INDEX idx_labor_law_lookup ON public.labor_law_rules USING btree (facility_id, region, effective_date);


--
-- Name: idx_role_mappings_user_id; Type: INDEX; Schema: public; Owner: vis_user
--

CREATE INDEX idx_role_mappings_user_id ON public.role_mappings USING btree (user_id);


--
-- Name: idx_shift_assignments_facility; Type: INDEX; Schema: public; Owner: vis_user
--

CREATE INDEX idx_shift_assignments_facility ON public.shift_assignments USING btree (facility_id);


--
-- Name: idx_shift_assignments_staff_time; Type: INDEX; Schema: public; Owner: vis_user
--

CREATE INDEX idx_shift_assignments_staff_time ON public.shift_assignments USING btree (staff_id, start_time, end_time);


--
-- Name: idx_shift_change_requests_staff; Type: INDEX; Schema: public; Owner: vis_user
--

CREATE INDEX idx_shift_change_requests_staff ON public.shift_change_requests USING btree (staff_id);


--
-- Name: idx_shift_change_requests_status; Type: INDEX; Schema: public; Owner: vis_user
--

CREATE INDEX idx_shift_change_requests_status ON public.shift_change_requests USING btree (status);


--
-- Name: idx_staff_deleted_at; Type: INDEX; Schema: public; Owner: vis_user
--

CREATE INDEX idx_staff_deleted_at ON public.staff USING btree (deleted_at);


--
-- Name: idx_staff_name; Type: INDEX; Schema: public; Owner: vis_user
--

CREATE INDEX idx_staff_name ON public.staff USING btree (name);


--
-- Name: idx_users_staff_id; Type: INDEX; Schema: public; Owner: vis_user
--

CREATE UNIQUE INDEX idx_users_staff_id ON public.users USING btree (staff_id) WHERE (staff_id IS NOT NULL);


--
-- Name: idx_users_username; Type: INDEX; Schema: public; Owner: vis_user
--

CREATE INDEX idx_users_username ON public.users USING btree (username);


--
-- Name: idx_weekly_rosters_facility_week; Type: INDEX; Schema: public; Owner: vis_user
--

CREATE INDEX idx_weekly_rosters_facility_week ON public.weekly_rosters USING btree (facility_id, week_start_date);


--
-- Name: assignments assignments_roster_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.assignments
    ADD CONSTRAINT assignments_roster_id_fkey FOREIGN KEY (roster_id) REFERENCES public.rosters(id) ON DELETE CASCADE;


--
-- Name: assignments assignments_staff_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.assignments
    ADD CONSTRAINT assignments_staff_id_fkey FOREIGN KEY (staff_id) REFERENCES public.staff_members(id);


--
-- Name: compliance_violation_detail compliance_violation_detail_check_result_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.compliance_violation_detail
    ADD CONSTRAINT compliance_violation_detail_check_result_id_fkey FOREIGN KEY (check_result_id) REFERENCES public.compliance_check_result(id) ON DELETE CASCADE;


--
-- Name: facility_user_scopes facility_user_scopes_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.facility_user_scopes
    ADD CONSTRAINT facility_user_scopes_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;


--
-- Name: users fk_users_staff_member; Type: FK CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT fk_users_staff_member FOREIGN KEY (staff_id) REFERENCES public.staff_members(id) ON DELETE SET NULL;


--
-- Name: role_mappings role_mappings_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.role_mappings
    ADD CONSTRAINT role_mappings_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;


--
-- Name: roster_ai_suggestions roster_ai_suggestions_roster_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.roster_ai_suggestions
    ADD CONSTRAINT roster_ai_suggestions_roster_id_fkey FOREIGN KEY (roster_id) REFERENCES public.rosters(id) ON DELETE CASCADE;


--
-- Name: roster_assignments roster_assignments_roster_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.roster_assignments
    ADD CONSTRAINT roster_assignments_roster_id_fkey FOREIGN KEY (roster_id) REFERENCES public.weekly_rosters(id) ON DELETE CASCADE;


--
-- Name: roster_assignments roster_assignments_staff_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.roster_assignments
    ADD CONSTRAINT roster_assignments_staff_id_fkey FOREIGN KEY (staff_id) REFERENCES public.staff_members(id);


--
-- Name: roster_compliance_issues roster_compliance_issues_roster_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.roster_compliance_issues
    ADD CONSTRAINT roster_compliance_issues_roster_id_fkey FOREIGN KEY (roster_id) REFERENCES public.rosters(id) ON DELETE CASCADE;


--
-- Name: roster_holiday_warnings roster_holiday_warnings_roster_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.roster_holiday_warnings
    ADD CONSTRAINT roster_holiday_warnings_roster_id_fkey FOREIGN KEY (roster_id) REFERENCES public.rosters(id) ON DELETE CASCADE;


--
-- Name: shift_assignments shift_assignments_staff_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.shift_assignments
    ADD CONSTRAINT shift_assignments_staff_id_fkey FOREIGN KEY (staff_id) REFERENCES public.staff_members(id);


--
-- Name: shift_assignments shift_assignments_weekly_roster_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.shift_assignments
    ADD CONSTRAINT shift_assignments_weekly_roster_id_fkey FOREIGN KEY (weekly_roster_id) REFERENCES public.weekly_rosters(id) ON DELETE CASCADE;


--
-- Name: shift_change_requests shift_change_requests_staff_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.shift_change_requests
    ADD CONSTRAINT shift_change_requests_staff_id_fkey FOREIGN KEY (staff_id) REFERENCES public.staff_members(id);


--
-- Name: shift_change_requests shift_change_requests_target_staff_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.shift_change_requests
    ADD CONSTRAINT shift_change_requests_target_staff_id_fkey FOREIGN KEY (target_staff_id) REFERENCES public.staff_members(id);


--
-- Name: shift_template_skills shift_template_skills_shift_template_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.shift_template_skills
    ADD CONSTRAINT shift_template_skills_shift_template_id_fkey FOREIGN KEY (shift_template_id) REFERENCES public.shift_templates(id) ON DELETE CASCADE;


--
-- Name: staff_skills staff_skills_staff_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: vis_user
--

ALTER TABLE ONLY public.staff_skills
    ADD CONSTRAINT staff_skills_staff_id_fkey FOREIGN KEY (staff_id) REFERENCES public.staff_members(id) ON DELETE CASCADE;


--
-- PostgreSQL database dump complete
--

\unrestrict JdkkdTcSp25hZj3p6nM6t8DFcta6DyoiGShBiBgrbaOldguKaw6c7S840lheM92

