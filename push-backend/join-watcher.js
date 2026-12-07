function participantsByActivity(value) {
  const result = new Map();
  Object.entries(value || {}).forEach(([activityId, activity]) => {
    const participants = activity && activity.participants ? activity.participants : {};
    result.set(activityId, new Set(Object.keys(participants).filter((key) => participants[key] === true)));
  });
  return result;
}

function findNewJoins(previous, current) {
  const joins = [];
  current.forEach((participants, activityId) => {
    const before = previous.get(activityId) || new Set();
    participants.forEach((key) => {
      if (!before.has(key) && before.size > 0) {
        joins.push({ activityId, joiner: key, recipients: [...before] });
      }
    });
  });
  return joins;
}

function userIdFromKey(key) {
  try {
    return decodeURIComponent(key);
  } catch (error) {
    return null;
  }
}

module.exports = { participantsByActivity, findNewJoins, userIdFromKey };
