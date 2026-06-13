---
name: steering-file-generator
description: Generate well-structured steering files for Kiro with proper front matter, inclusion modes, and best practices. Use when the user asks to create steering files, add project documentation, set up workspace guidelines, or configure Kiro knowledge. Keywords include "create steering file", "generate steering", "add steering", "project documentation", "workspace guidelines", "steering file", "kiro knowledge", "project rules", "conventions".
---

# Steering File Generator Skill

Generate well-structured steering files following Kiro's standards with proper front matter, inclusion modes, and best practices.

## When to Use

Use when the user asks to:
- Create new steering files
- Generate project documentation for Kiro
- Set up workspace guidelines or conventions
- Add domain-specific knowledge (API standards, testing patterns, etc.)
- Configure Kiro's understanding of the project

## Steering File Standards

### File Structure

Every steering file should follow this structure:

```markdown
---
inclusion: [always|fileMatch|manual|auto]
[additional front matter fields based on inclusion mode]
---

# Steering File Title

Brief description of what this steering file covers.

## [Section Headers]

Content organized with clear sections...
```

## Inclusion Modes

### 1. Always Included (Default)

**When to use:** Core standards that apply to ALL code generation
- Technology stack preferences
- Coding conventions
- Security policies
- Workspace-wide architectural principles

**Front matter:**
```yaml
---
inclusion: always
---
```

**Examples:**
- `tech-stack.md` - Preferred frameworks and libraries
- `code-conventions.md` - Naming patterns, file organization
- `security-policies.md` - Authentication, validation rules

### 2. Conditional Inclusion (fileMatch)

**When to use:** Specialized guidance for specific file types or directories
- Component patterns for React files
- API design rules for API routes
- Testing approaches for test files

**Front matter (single pattern):**
```yaml
---
inclusion: fileMatch
fileMatchPattern: "components/**/*.tsx"
---
```

**Front matter (multiple patterns):**
```yaml
---
inclusion: fileMatch
fileMatchPattern: ["**/*.ts", "**/*.tsx", "**/tsconfig.*.json"]
---
```

**Common patterns:**
- `"*.tsx"` - React components and JSX files
- `"app/api/**/*"` - API routes and backend logic
- `"**/*.test.*"` - Test files and testing utilities
- `"src/components/**/*"` - Component-specific guidelines
- `"*.md"` - Documentation files
- `["**/*.ts", "**/*.tsx"]` - All TypeScript files

**Examples:**
- `component-patterns.md` - React component standards
- `api-design.md` - REST API conventions
- `testing-patterns.md` - Test file structure

### 3. Manual Inclusion

**When to use:** On-demand specialized context
- Troubleshooting guides
- Migration procedures
- Performance optimization tips
- Context-heavy documentation

**Front matter:**
```yaml
---
inclusion: manual
---
```

**Usage:** User types `#filename` or `/filename` in chat to include

**Examples:**
- `troubleshooting-guide.md` - Debug workflows
- `performance-optimization.md` - Performance tips
- `deployment-procedures.md` - Deployment steps

### 4. Auto Inclusion

**When to use:** Context-heavy guidance that should load automatically when relevant
- Specialized domain knowledge
- Complex workflows triggered by keywords
- Detailed reference material

**Front matter:**
```yaml
---
inclusion: auto
name: api-design
description: REST API design patterns and conventions. Use when creating or modifying API endpoints.
---
```

**Required fields:**
- `name`: Identifier for the steering file
- `description`: When to include this file (Kiro matches against requests)

**Examples:**
- `database-patterns.md` - Database schema and query patterns
- `form-validation.md` - Form handling and validation rules
- `state-management.md` - State management architecture

## File References

Link to live workspace files to keep steering current:

```markdown
#[[file:api/openapi.yaml]]
#[[file:components/ui/button.tsx]]
#[[file:.env.example]]
```

**When to use file references:**
- API specifications (OpenAPI, GraphQL schemas)
- Config file examples
- Reference implementations
- Template files

## Steering File Generation Workflow

### 1. Determine Purpose and Scope

Ask yourself:
- What domain does this cover? (API design, testing, components, etc.)
- Who needs this information? (all developers, specific domains)
- How often is it needed? (always, conditional, on-demand)

### 2. Choose Inclusion Mode

- **Always:** Core standards used in every interaction
- **FileMatch:** Domain-specific, file-type dependent
- **Manual:** Specialized, used occasionally
- **Auto:** Complex context, keyword-triggered

### 3. Select Appropriate Location

**Workspace steering** (`f:\PROJECT\web-app\.kiro\steering\`):
- Project-specific standards
- Team conventions for this codebase
- Local architectural decisions

**Global steering** (`~/.kiro/steering/`):
- Personal preferences across all projects
- Company-wide standards
- Reusable conventions

### 4. Structure Content

Use clear sections:
```markdown
# Title

Brief description

## Overview
High-level explanation

## Standards
Specific rules and patterns

## Examples
Code snippets and demonstrations

## Anti-patterns
What to avoid

## References
Links to documentation
```

### 5. Write Clear, Actionable Content

**Good:**
```markdown
## Component Naming

Use PascalCase for component files and exports:
- `UserProfile.tsx` exports `UserProfile`
- `SettingsPanel.tsx` exports `SettingsPanel`

Avoid generic names like `Component.tsx` or `index.tsx` for components.
```

**Bad:**
```markdown
## Naming
Name things properly.
```

### 6. Include Code Examples

Provide before/after examples:

```markdown
## Correct:
\`\`\`typescript
export function UserProfile({ name }: Props) {
  return <div>{name}</div>
}
\`\`\`

## Avoid:
\`\`\`typescript
export default ({ name }) => <div>{name}</div>
\`\`\`
```

### 7. Add Context and Rationale

Explain WHY decisions were made:

```markdown
## Import Order

Organize imports as follows:
1. React and external libraries
2. Internal utilities and hooks
3. Components
4. Types
5. Styles

**Rationale:** This reduces merge conflicts and makes dependencies clear.
```

## Common Steering File Types

### API Standards (`api-standards.md`)
- REST conventions
- Error response formats
- Authentication flows
- Versioning strategies
- Endpoint naming patterns
- HTTP status code usage

**Suggested inclusion:** `fileMatch: "app/api/**/*"` or `auto`

### Testing Standards (`testing-standards.md`)
- Unit test patterns
- Integration test strategies
- Mocking approaches
- Coverage expectations
- Testing library preferences
- Test file organization

**Suggested inclusion:** `fileMatch: "**/*.test.*"` or `fileMatch: "**/*.spec.*"`

### Code Conventions (`code-conventions.md`)
- Naming patterns
- File organization
- Import ordering
- Architectural decisions
- Code structure preferences
- Anti-patterns to avoid

**Suggested inclusion:** `always`

### Security Guidelines (`security-policies.md`)
- Authentication requirements
- Data validation rules
- Input sanitization
- Vulnerability prevention
- Secure coding practices
- Secrets management

**Suggested inclusion:** `always`

### Component Patterns (`component-patterns.md`)
- Component structure
- Props interfaces
- Styling approaches
- Accessibility requirements
- State management
- Composition patterns

**Suggested inclusion:** `fileMatch: ["**/*.tsx", "**/*.jsx"]`

### Deployment Process (`deployment-workflow.md`)
- Build procedures
- Environment configurations
- Deployment steps
- Rollback strategies
- CI/CD pipeline details
- Environment variables

**Suggested inclusion:** `manual`

## Best Practices

### Keep Files Focused
- One domain per file
- Clear, descriptive names
- Single responsibility

### Use Clear Names
- `api-rest-conventions.md` - Clear domain
- `testing-unit-patterns.md` - Specific scope
- `components-form-validation.md` - Focused topic

### Include Context
- Explain WHY decisions were made
- Provide rationale for standards
- Document trade-offs

### Provide Examples
- Code snippets
- Before/after comparisons
- Real-world scenarios

### Security First
- Never include API keys
- No passwords or tokens
- No sensitive configuration values
- Use placeholders: `API_KEY=your_key_here`

### Maintain Regularly
- Review during sprint planning
- Update when patterns evolve
- Test file references after restructuring
- Treat as code (review, version control)

## Quality Checklist

Before delivering a steering file:

- [ ] Front matter is correctly formatted
- [ ] Inclusion mode matches use case
- [ ] File location is appropriate (workspace vs global)
- [ ] Content is well-organized with clear sections
- [ ] Examples are provided where helpful
- [ ] No sensitive data included
- [ ] File references use correct paths
- [ ] Naming follows conventions (kebab-case)
- [ ] Rationale is provided for key decisions
- [ ] Language is clear and actionable

## Deliverables

When generating steering files, provide:

1. **Complete steering file** with proper front matter
2. **File location** (workspace or global)
3. **Usage instructions** (how it will be activated)
4. **Brief explanation** of inclusion mode choice
5. **Any file references** that should be added

## Example Output

When user asks: "Create a steering file for our API design standards"

Provide:
```markdown
I'll create an API design standards steering file with conditional inclusion for API routes.

**File:** `f:\PROJECT\web-app\.kiro\steering\api-standards.md`
**Inclusion Mode:** fileMatch - Automatically included when working with API files
**Activation:** Triggers when editing files in `app/api/**/*`

[Full file content here]
```

## Notes

- Workspace steering takes precedence over global steering
- Multiple steering files can be active simultaneously
- File references are live - changes to referenced files are reflected
- Manual inclusion files appear as slash commands in chat (`/filename`)
- Auto inclusion files also appear as slash commands for explicit activation
