'use strict';

const MESSAGE =
  'Rule read-like-a-book (stepdown order): "{{callee}}" must come after "{{caller}}", the first function that calls it.';

function childNodesOf(node) {
  return Object.entries(node)
    .filter(([key]) => {
      return key !== 'parent';
    })
    .flatMap(([, value]) => {
      return Array.isArray(value) ? value : [value];
    })
    .filter((value) => {
      return value !== null && typeof value === 'object' && typeof value.type === 'string';
    });
}

function collectNames(node, matchName) {
  const names = new Set();
  const pending = [node];
  while (pending.length > 0) {
    const current = pending.pop();
    const name = matchName(current);
    if (name !== undefined) {
      names.add(name);
    }
    pending.push(...childNodesOf(current));
  }
  return names;
}

function memberNameOf(node) {
  if (node.type !== 'MemberExpression' || node.object.type !== 'ThisExpression') {
    return undefined;
  }
  return node.property.type === 'Identifier' || node.property.type === 'PrivateIdentifier'
    ? node.property.name
    : undefined;
}

function identifierNameOf(node) {
  return node.type === 'Identifier' ? node.name : undefined;
}

function isFunctionMember(member) {
  const isMethod = member.type === 'MethodDefinition' && member.kind === 'method';
  const isFunctionProperty =
    member.type === 'PropertyDefinition' &&
    member.value !== null &&
    (member.value.type === 'ArrowFunctionExpression' || member.value.type === 'FunctionExpression');
  const hasName = member.key.type === 'Identifier' || member.key.type === 'PrivateIdentifier';
  return (isMethod || isFunctionProperty) && hasName;
}

function topLevelFunctionOf(statement) {
  const declaration =
    statement.type === 'ExportNamedDeclaration' || statement.type === 'ExportDefaultDeclaration'
      ? statement.declaration
      : statement;
  return declaration !== null &&
    declaration.type === 'FunctionDeclaration' &&
    declaration.id !== null
    ? declaration
    : undefined;
}

function reportCallersAfterCallees(context, functions, matchName) {
  const indexByName = new Map(
    functions.map((entry, index) => {
      return [entry.name, index];
    }),
  );
  const firstCallerByCallee = new Map();
  functions.forEach((caller, callerIndex) => {
    collectNames(caller.body, matchName).forEach((calleeName) => {
      const isOtherKnownFunction = indexByName.has(calleeName) && calleeName !== caller.name;
      if (isOtherKnownFunction && !firstCallerByCallee.has(calleeName)) {
        firstCallerByCallee.set(calleeName, callerIndex);
      }
    });
  });
  firstCallerByCallee.forEach((callerIndex, calleeName) => {
    const calleeIndex = indexByName.get(calleeName);
    if (calleeIndex < callerIndex) {
      context.report({
        node: functions[calleeIndex].node,
        messageId: 'stepdown',
        data: { callee: calleeName, caller: functions[callerIndex].name },
      });
    }
  });
}

module.exports = {
  meta: {
    type: 'suggestion',
    docs: {
      description: 'Each function comes after the first function that calls it (stepdown order).',
    },
    messages: { stepdown: MESSAGE },
    schema: [],
  },
  create(context) {
    return {
      ClassBody(classBody) {
        const methods = classBody.body.filter(isFunctionMember).map((member) => {
          return { name: member.key.name, node: member, body: member.value };
        });
        reportCallersAfterCallees(context, methods, memberNameOf);
      },
      Program(program) {
        const functions = program.body
          .map(topLevelFunctionOf)
          .filter((declaration) => {
            return declaration !== undefined;
          })
          .map((declaration) => {
            return { name: declaration.id.name, node: declaration, body: declaration.body };
          });
        reportCallersAfterCallees(context, functions, identifierNameOf);
      },
    };
  },
};
