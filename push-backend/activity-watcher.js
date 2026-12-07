const MIN_USER_UPDATED_AT = 1000;
const MAX_TITLE_LENGTH = 100;

function newActivityTitles(changes) {
  return changes
    .filter((change) => change.type === "added" && Number(change.data.updatedAt) > MIN_USER_UPDATED_AT)
    .map((change) => String(change.data.title || "").trim().slice(0, MAX_TITLE_LENGTH));
}

module.exports = { newActivityTitles };
