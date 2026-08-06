# GlobalSlackNotifierPlugin

# Setup
1. Setup [Slack Plugin](https://github.com/jenkinsci/slack-plugin)
2. Setup Global Slack Messages in Global Configuration

# Global Slack Messages
1. Set XXXMessage
2. Check notify on build XXX
3. Set channel notifying, if necessary.(default is Slack Plugin's Channel)

* XXX is build result

![image](img/globalslackmessage.png)

# Limiting notifications to certain folders
By default every job on the controller notifies. To restrict this, set
**Only notify for jobs in these folders** to a comma separated list of folder paths:

```
PROD,PREPROD
```

* Leave it **empty to notify for every job** (the default behaviour).
* Entries are matched as folder path prefixes against a job's full name, so `PROD`
  matches `PROD/web` and `PROD/backend/api`, but not a root job named
  `PRODUCTION-notes`, and not `DEV/PROD/web`.
* Nested folders can be named directly, e.g. `team-a/PROD`.
* Matching is case sensitive, because Jenkins item names are.

Note that renaming or moving a folder listed here changes which jobs notify.
