import logging
from langgraph.graph import StateGraph, END
from agents.roster_generation.state import RosterGenerationState
from agents.roster_generation.nodes import (
    validate_inputs_node,
    generate_roster_node,
    check_compliance_node,
    optimize_coverage_node,
    format_response_node
)

logger = logging.getLogger(__name__)

def should_continue_after_validation(state: RosterGenerationState) -> str:
    if state.get('validation_passed', False):
        return 'generate'
    else:
        return 'end'

def should_continue_after_generation(state: RosterGenerationState) -> str:
    if state.get('status') == 'generated':
        return 'check_compliance'
    else:
        return 'end'

# One repair pass only. generate_roster_node increments repair_attempts before calling the model,
# so a generation that throws cannot spin this loop. Bounded at 2 LLM calls per request.
MAX_REPAIR_ATTEMPTS = 1

def should_continue_after_compliance(state: RosterGenerationState) -> str:
    if state.get('status') != 'compliance_checked':
        return 'end'

    if not state.get('compliance_passed', False) and state.get('repair_attempts', 0) <= MAX_REPAIR_ATTEMPTS:
        logger.info("Compliance failed; routing back to generation for a repair pass")
        return 'regenerate'

    return 'optimize'

def create_roster_generation_workflow():
    try:
        workflow = StateGraph(RosterGenerationState)
        
        workflow.add_node('validate_inputs', validate_inputs_node)
        workflow.add_node('generate_roster', generate_roster_node)
        workflow.add_node('check_compliance', check_compliance_node)
        workflow.add_node('optimize_coverage', optimize_coverage_node)
        workflow.add_node('format_response', format_response_node)
        
        workflow.set_entry_point('validate_inputs')
        
        workflow.add_conditional_edges(
            'validate_inputs',
            should_continue_after_validation,
            {
                'generate': 'generate_roster',
                'end': END
            }
        )
        
        workflow.add_conditional_edges(
            'generate_roster',
            should_continue_after_generation,
            {
                'check_compliance': 'check_compliance',
                'end': END
            }
        )
        
        workflow.add_conditional_edges(
            'check_compliance',
            should_continue_after_compliance,
            {
                'optimize': 'optimize_coverage',
                'regenerate': 'generate_roster',
                'end': END
            }
        )
        
        workflow.add_edge('optimize_coverage', 'format_response')
        workflow.add_edge('format_response', END)
        
        compiled_workflow = workflow.compile()
        
        logger.info("Roster generation workflow compiled successfully")
        return compiled_workflow
        
    except Exception as e:
        logger.error(f"Error creating roster generation workflow: {e}")
        raise